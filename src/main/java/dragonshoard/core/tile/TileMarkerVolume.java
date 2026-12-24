package dragonshoard.core.tile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import dragonshoard.api.tiles.ITileAreaProvider;
import dragonshoard.core.marker.MarkerSubCache;
import dragonshoard.core.marker.VolumeCache;
import dragonshoard.core.marker.VolumeConnection;
import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.core.util.PositionUtil;
import dragonshoard.core.util.data.Box;
import dragonshoard.core.util.data.IdAllocator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

public class TileMarkerVolume extends TileMarker<VolumeConnection>
        implements ITileAreaProvider {

    public static final IdAllocator IDS =
            TileBC_Neptune.IDS.makeChild("marker_volume");

    public static final int NET_SIGNALS_ON =
            IDS.allocId("SIGNALS_ON");

    public static final int NET_SIGNALS_OFF =
            IDS.allocId("SIGNALS_OFF");

    private boolean showSignals = false;

    public TileMarkerVolume(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    @Override
    public IdAllocator getIdAllocator() {
        return IDS;
    }

    public boolean isShowingSignals() {
        return showSignals;
    }

    @Override
    public VolumeCache getCache() {
        return VolumeCache.INSTANCE;
    }

    @Override
    public boolean isActiveForRender() {
        return showSignals || getCurrentConnection() != null;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        showSignals = tag.getBoolean("showSignals");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("showSignals", showSignals);
    }

    public void switchSignals() {
        if (level == null || level.isClientSide) {
            return;
        }

        showSignals = !showSignals;
        setChanged();

        sendNetworkUpdate(
                showSignals ? NET_SIGNALS_ON : NET_SIGNALS_OFF
        );
    }

    private void readNewSignalState(boolean shouldShow) {
        boolean before = isActiveForRender();
        showSignals = shouldShow;

        if (before != isActiveForRender()) {
            redrawBlock();
        }
    }

    @Override
    public void writePayload(
            int id,
            PacketBufferBC buffer,
            LogicalSide side
    ) {
        super.writePayload(id, buffer, side);

        if (side == LogicalSide.SERVER && id == NET_RENDER_DATA) {
            buffer.writeBoolean(showSignals);
        }
    }

    @Override
    public void readPayload(
            int id,
            PacketBufferBC buffer,
            LogicalSide side,
            NetworkEvent.Context context
    ) throws IOException {
        super.readPayload(id, buffer, side, context);

        if (side != LogicalSide.CLIENT) {
            return;
        }

        if (id == NET_SIGNALS_ON) {
            readNewSignalState(true);
        } else if (id == NET_SIGNALS_OFF) {
            readNewSignalState(false);
        } else if (id == NET_RENDER_DATA) {
            readNewSignalState(buffer.readBoolean());
        }
    }

    @Override
    public AABB getRenderBoundingBox() {
        BlockPos pos = getBlockPos();

        return new AABB(
                pos.getX() - 256,
                pos.getY() - 256,
                pos.getZ() - 256,
                pos.getX() + 257,
                pos.getY() + 257,
                pos.getZ() + 257
        );
    }

    public void onManualConnectionAttempt(Player player) {
        MarkerSubCache<VolumeConnection> cache = getLocalCache();

        for (BlockPos other : cache.getValidConnections(getBlockPos())) {
            cache.tryConnect(getBlockPos(), other);
        }

        VolumeConnection connection = getCurrentConnection();

        if (connection != null) {
            for (BlockPos corner : PositionUtil.getCorners(
                    connection.getBox().min(),
                    connection.getBox().max()
            )) {
                if (!connection.getMarkerPositions().contains(corner)
                        && cache.hasLoadedOrUnloadedMarker(corner)) {
                    connection.addMarker(corner);
                }
            }
        }
    }

    @Override
    public void onPlacedBy(LivingEntity placer, ItemStack stack) {
        super.onPlacedBy(placer, stack);

        MarkerSubCache<VolumeConnection> cache = getLocalCache();

        for (BlockPos other : cache.getValidConnections(getBlockPos())) {
            VolumeConnection connection = cache.getConnection(other);

            if (connection != null
                    && connection.getBox().isCorner(getBlockPos())) {
                if (connection.addMarker(getBlockPos())) {
                    break;
                }
            }
        }
    }

    @Override
    public void getDebugInfo(
            List<String> left,
            List<String> right,
            Direction side
    ) {
        super.getDebugInfo(left, right, side);

        left.add("Min = " + min());
        left.add("Max = " + max());
        left.add("Signals = " + showSignals);
    }

    @Override
    public BlockPos min() {
        VolumeConnection connection = getCurrentConnection();

        return connection == null
                ? getBlockPos()
                : connection.getBox().min();
    }

    @Override
    public BlockPos max() {
        VolumeConnection connection = getCurrentConnection();

        return connection == null
                ? getBlockPos()
                : connection.getBox().max();
    }

    @Override
    public void removeFromWorld() {
        if (level == null || level.isClientSide) {
            return;
        }

        VolumeConnection connection = getCurrentConnection();

        if (connection == null) {
            return;
        }

        List<BlockPos> positions =
                new ArrayList<>(connection.getMarkerPositions());

        for (BlockPos markerPos : positions) {
            level.destroyBlock(markerPos, true);
        }
    }

    @Override
    public boolean isValidFromLocation(BlockPos pos) {
        VolumeConnection connection = getCurrentConnection();

        if (connection == null) {
            return false;
        }

        Box box = connection.getBox();

        if (box.contains(pos)) {
            return false;
        }

        for (BlockPos corner : PositionUtil.getCorners(
                box.min(),
                box.max()
        )) {
            if (PositionUtil.isNextTo(corner, pos)) {
                return true;
            }
        }

        return false;
    }
}