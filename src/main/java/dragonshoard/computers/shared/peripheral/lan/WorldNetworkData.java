package dragonshoard.computers.shared.peripheral.lan;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Stores and manages LAN cable networks for a world.
 *
 * All network modifications must happen on the server thread.
 */
public class WorldNetworkData extends SavedData {

    private static final String DATA_NAME = "computercraft_lan_networks";

    private static final String TAG_NETWORKS = "Networks";
    private static final String TAG_TYPE = "Type";
    private static final String TAG_CABLES = "Cables";
    private static final String TAG_NICS = "NICs";

    private static final String TAG_X = "X";
    private static final String TAG_Y = "Y";
    private static final String TAG_Z = "Z";

    public static final class CableNet {

        public final int cableType;

        public final Set<BlockPos> cables = new HashSet<>();
        public final Set<BlockPos> nics = new HashSet<>();

        private CableNet(int cableType) {
            this.cableType = cableType;
        }
    }

    private final Map<BlockPos, CableNet> cables = new HashMap<>();

    public WorldNetworkData() {
    }

    /**
     * Retrieves the LAN network data for a server world.
     */
    public static WorldNetworkData getForWorld(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
            WorldNetworkData::load,
            WorldNetworkData::new,
            DATA_NAME
        );
    }

    /**
     * Loads saved LAN networks.
     */
    public static WorldNetworkData load(CompoundTag tag) {
        WorldNetworkData data = new WorldNetworkData();

        ListTag networks = tag.getList(TAG_NETWORKS, Tag.TAG_COMPOUND);

        for (int i = 0; i < networks.size(); i++) {
            CompoundTag networkTag = networks.getCompound(i);

            int type = networkTag.getInt(TAG_TYPE);
            CableNet net = new CableNet(type);

            ListTag cableList = networkTag.getList(TAG_CABLES, Tag.TAG_COMPOUND);

            for (int j = 0; j < cableList.size(); j++) {
                BlockPos pos = readPosition(cableList.getCompound(j));

                net.cables.add(pos);
                data.cables.put(pos, net);
            }

            ListTag nicList = networkTag.getList(TAG_NICS, Tag.TAG_COMPOUND);

            for (int j = 0; j < nicList.size(); j++) {
                net.nics.add(readPosition(nicList.getCompound(j)));
            }
        }

        return data;
    }

    /**
     * Saves all LAN networks.
     */
    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag networks = new ListTag();

        Set<CableNet> uniqueNetworks = new HashSet<>(cables.values());

        for (CableNet net : uniqueNetworks) {
            CompoundTag networkTag = new CompoundTag();

            networkTag.putInt(TAG_TYPE, net.cableType);

            ListTag cableList = new ListTag();

            for (BlockPos pos : net.cables) {
                cableList.add(writePosition(pos));
            }

            ListTag nicList = new ListTag();

            for (BlockPos pos : net.nics) {
                nicList.add(writePosition(pos));
            }

            networkTag.put(TAG_CABLES, cableList);
            networkTag.put(TAG_NICS, nicList);

            networks.add(networkTag);
        }

        tag.put(TAG_NETWORKS, networks);

        return tag;
    }

    private static CompoundTag writePosition(BlockPos pos) {
        CompoundTag tag = new CompoundTag();

        tag.putInt(TAG_X, pos.getX());
        tag.putInt(TAG_Y, pos.getY());
        tag.putInt(TAG_Z, pos.getZ());

        return tag;
    }

    private static BlockPos readPosition(CompoundTag tag) {
        return new BlockPos(
            tag.getInt(TAG_X),
            tag.getInt(TAG_Y),
            tag.getInt(TAG_Z)
        );
    }

    /**
     * Returns the network containing the specified position.
     */
    public CableNet getNet(BlockPos pos) {
        return cables.get(pos);
    }

    /**
     * Adds a NIC to the network.
     * NICs are also treated as cables.
     */
    public void addNIC(BlockPos pos, int wireType) {
        addCable(pos, wireType);

        CableNet net = cables.get(pos);

        if (net != null) {
            net.nics.add(pos);
            setDirty();
        }
    }

    /**
     * Removes a NIC from its network.
     */
    public void removeNIC(BlockPos pos) {
        CableNet net = cables.get(pos);

        if (net != null) {
            net.nics.remove(pos);
        }

        removeCable(pos);
    }

    /**
     * Adds a cable and merges adjacent networks of the same type.
     */
    public void addCable(BlockPos pos, int type) {
        pos = pos.immutable();

        if (cables.containsKey(pos)) {
            return;
        }

        CableNet net = null;

        for (Direction direction : Direction.values()) {
            BlockPos neighbour = pos.relative(direction);
            CableNet adjacent = cables.get(neighbour);

            if (adjacent == null || adjacent.cableType != type) {
                continue;
            }

            if (net == null) {
                net = adjacent;
            } else {
                net = mergeNets(net, adjacent);
            }
        }

        if (net == null) {
            net = new CableNet(type);
        }

        net.cables.add(pos);
        cables.put(pos, net);

        setDirty();
    }

    /**
     * Removes a cable and splits its network if necessary.
     */
    public void removeCable(BlockPos pos) {
        CableNet net = cables.remove(pos);

        if (net == null) {
            return;
        }

        net.cables.remove(pos);
        net.nics.remove(pos);

        splitNet(net);

        setDirty();
    }

    /**
     * Merges two networks.
     * The larger network is retained to reduce copying.
     */
    private CableNet mergeNets(CableNet first, CableNet second) {
        if (first == second) {
            return first;
        }

        if (first.cables.size() < second.cables.size()) {
            return mergeNets(second, first);
        }

        for (BlockPos pos : second.cables) {
            first.cables.add(pos);
            cables.put(pos, first);
        }

        first.nics.addAll(second.nics);

        second.cables.clear();
        second.nics.clear();

        return first;
    }

    /**
     * Rebuilds the disconnected portions of a network after cable removal.
     */
    private void splitNet(CableNet oldNet) {
        Set<BlockPos> remaining = new HashSet<>(oldNet.cables);

        oldNet.cables.clear();
        oldNet.nics.removeIf(pos -> !remaining.contains(pos));

        while (!remaining.isEmpty()) {
            BlockPos start = remaining.iterator().next();

            CableNet newNet = new CableNet(oldNet.cableType);

            Queue<BlockPos> open = new ArrayDeque<>();
            open.add(start);
            remaining.remove(start);

            while (!open.isEmpty()) {
                BlockPos current = open.poll();

                newNet.cables.add(current);

                if (oldNet.nics.contains(current)) {
                    newNet.nics.add(current);
                }

                for (Direction direction : Direction.values()) {
                    BlockPos neighbour = current.relative(direction);

                    if (remaining.remove(neighbour)) {
                        open.add(neighbour);
                    }
                }
            }

            for (BlockPos pos : newNet.cables) {
                cables.put(pos, newNet);
            }
        }
    }
}