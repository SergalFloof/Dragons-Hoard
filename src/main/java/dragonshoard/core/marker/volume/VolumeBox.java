
package dragonshoard.core.marker.volume;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

import io.netty.buffer.Unpooled;

import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.core.util.data.Box;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class VolumeBox {

    public final Level world;

    public UUID id;
    public Box box;

    private UUID player = null;
    private UUID oldPlayer = null;

    private BlockPos held = null;
    private double dist = 0;

    private BlockPos oldMin = null;
    private BlockPos oldMax = null;

    public final Map<EnumAddonSlot, Addon> addons =
            new EnumMap<>(EnumAddonSlot.class);

    public final List<Lock> locks = new ArrayList<>();

    public VolumeBox(Level world, BlockPos at) {
        if (world == null) {
            throw new NullPointerException("world");
        }

        this.world = world;
        id = UUID.randomUUID();
        box = new Box(at, at);
    }

    public VolumeBox(Level world, CompoundTag nbt) {
        if (world == null) {
            throw new NullPointerException("world");
        }

        this.world = world;

        id = nbt.getUUID("id");

        box = new Box();
        box.initialize(nbt.getCompound("box"));

        player = nbt.hasUUID("player")
                ? nbt.getUUID("player")
                : null;

        oldPlayer = nbt.hasUUID("oldPlayer")
                ? nbt.getUUID("oldPlayer")
                : null;

        if (nbt.contains("held", Tag.TAG_COMPOUND)) {
            held = net.minecraft.nbt.NbtUtils.readBlockPos(
                    nbt.getCompound("held")
            );
        }

        dist = nbt.getDouble("dist");

        if (nbt.contains("oldMin", Tag.TAG_COMPOUND)) {
            oldMin = net.minecraft.nbt.NbtUtils.readBlockPos(
                    nbt.getCompound("oldMin")
            );
        }

        if (nbt.contains("oldMax", Tag.TAG_COMPOUND)) {
            oldMax = net.minecraft.nbt.NbtUtils.readBlockPos(
                    nbt.getCompound("oldMax")
            );
        }

        ListTag addonList = nbt.getList(
                "addons",
                Tag.TAG_COMPOUND
        );

        for (int i = 0; i < addonList.size(); i++) {
            CompoundTag entry = addonList.getCompound(i);

            ResourceLocation addonName =
                    ResourceLocation.tryParse(
                            entry.getString("addonClass")
                    );

            if (addonName == null) {
                continue;
            }

            Class<? extends Addon> addonClass =
                    AddonsRegistry.INSTANCE.getClassByName(addonName);

            if (addonClass == null) {
                continue;
            }

            try {
                Addon addon = addonClass
                        .getDeclaredConstructor()
                        .newInstance();

                addon.volumeBox = this;
                addon.readFromNBT(entry.getCompound("addonData"));

                EnumAddonSlot slot = EnumAddonSlot.valueOf(
                        entry.getString("slot")
                );

                addons.put(slot, addon);
                addon.postReadFromNbt();

            } catch (ReflectiveOperationException
                    | IllegalArgumentException exception) {
                exception.printStackTrace();
            }
        }

        ListTag lockList = nbt.getList(
                "locks",
                Tag.TAG_COMPOUND
        );

        for (int i = 0; i < lockList.size(); i++) {
            Lock lock = new Lock();
            lock.readFromNBT(lockList.getCompound(i));
            locks.add(lock);
        }
    }

    public VolumeBox(Level world, PacketBufferBC buf)
            throws IOException {
        if (world == null) {
            throw new NullPointerException("world");
        }

        this.world = world;
        fromBytes(buf);
    }

    public boolean isEditing() {
        return player != null;
    }

    private void resetEditing() {
        oldMin = null;
        oldMax = null;
        held = null;
        dist = 0;
    }

    public void cancelEditing() {
        player = null;

        box.reset();
        box.extendToEncompass(oldMin);
        box.extendToEncompass(oldMax);

        resetEditing();
    }

    public void confirmEditing() {
        player = null;
        resetEditing();

        addons.values().forEach(Addon::onVolumeBoxSizeChange);
    }

    public void pauseEditing() {
        oldPlayer = player;
        player = null;
    }

    public void resumeEditing() {
        player = oldPlayer;
        oldPlayer = null;
    }

    public void setPlayer(Player player) {
        this.player = player.getGameProfile().getId();
    }

    public boolean isEditingBy(Player player) {
        return player != null
                && Objects.equals(
                        this.player,
                        player.getGameProfile().getId()
                );
    }

    public boolean isPausedEditingBy(Player player) {
        return player != null
                && oldPlayer != null
                && Objects.equals(
                        oldPlayer,
                        player.getGameProfile().getId()
                );
    }

    public Player getPlayer(Level level) {
        return player == null ? null : level.getPlayerByUUID(player);
    }

    public void setHeldDistOldMinOldMax(
            BlockPos held,
            double dist,
            BlockPos oldMin,
            BlockPos oldMax
    ) {
        this.held = held;
        this.dist = dist;
        this.oldMin = oldMin;
        this.oldMax = oldMax;
    }

    public BlockPos getHeld() {
        return held;
    }

    public double getDist() {
        return dist;
    }

    public Stream<Lock.Target> getLockTargetsStream() {
        return locks.stream()
                .flatMap(lock -> lock.targets.stream());
    }

    public CompoundTag writeToNBT() {
        CompoundTag nbt = new CompoundTag();

        nbt.putUUID("id", id);
        nbt.put("box", box.writeToNBT());

        if (player != null) {
            nbt.putUUID("player", player);
        }

        if (oldPlayer != null) {
            nbt.putUUID("oldPlayer", oldPlayer);
        }

        if (held != null) {
            nbt.put("held", net.minecraft.nbt.NbtUtils.writeBlockPos(held));
        }

        nbt.putDouble("dist", dist);

        if (oldMin != null) {
            nbt.put(
                    "oldMin",
                    net.minecraft.nbt.NbtUtils.writeBlockPos(oldMin)
            );
        }

        if (oldMax != null) {
            nbt.put(
                    "oldMax",
                    net.minecraft.nbt.NbtUtils.writeBlockPos(oldMax)
            );
        }

        ListTag addonList = new ListTag();

        for (Map.Entry<EnumAddonSlot, Addon> entry : addons.entrySet()) {
            Addon addon = entry.getValue();

            CompoundTag addonTag = new CompoundTag();

            addonTag.putString("slot", entry.getKey().name());

            ResourceLocation addonName =
                    AddonsRegistry.INSTANCE.getNameByClass(
                            addon.getClass()
                    );

            if (addonName == null) {
                throw new IllegalStateException(
                        "Unregistered addon class: "
                                + addon.getClass().getName()
                );
            }

            addonTag.putString("addonClass", addonName.toString());

            addonTag.put(
                    "addonData",
                    addon.writeToNBT(new CompoundTag())
            );

            addonList.add(addonTag);
        }

        nbt.put("addons", addonList);

        ListTag lockList = new ListTag();

        for (Lock lock : locks) {
            lockList.add(lock.writeToNBT());
        }

        nbt.put("locks", lockList);

        return nbt;
    }

    public void toBytes(PacketBufferBC buf) {
        buf.writeUUID(id);

        box.writeData(buf);

        buf.writeBoolean(player != null);

        if (player != null) {
            buf.writeUUID(player);
        }

        buf.writeInt(addons.size());

        addons.forEach((slot, addon) -> {
            buf.writeEnumValue(slot);

            ResourceLocation addonName =
                    AddonsRegistry.INSTANCE.getNameByClass(
                            addon.getClass()
                    );

            if (addonName == null) {
                throw new IllegalStateException(
                        "Unregistered addon class: "
                                + addon.getClass().getName()
                );
            }

            buf.writeUtf(addonName.toString());
            addon.toBytes(buf);
        });

        buf.writeInt(locks.size());

        locks.forEach(lock -> lock.toBytes(buf));
    }

    public void fromBytes(PacketBufferBC buf) throws IOException {
        id = buf.readUUID();

        box = new Box();
        box.readData(buf);

        player = buf.readBoolean()
                ? buf.readUUID()
                : null;

        Map<EnumAddonSlot, Addon> newAddons =
                new EnumMap<>(EnumAddonSlot.class);

        int count = buf.readInt();

        if (count < 0 || count > EnumAddonSlot.VALUES.length) {
            throw new IOException(
                    "Invalid addon count: " + count
            );
        }

        for (int i = 0; i < count; i++) {
            EnumAddonSlot slot =
                    buf.readEnumValue(EnumAddonSlot.class);

            ResourceLocation addonName =
                    ResourceLocation.tryParse(buf.readUtf(1024));

            if (addonName == null) {
                throw new IOException("Invalid addon registry name");
            }

            Class<? extends Addon> addonClass =
                    AddonsRegistry.INSTANCE.getClassByName(addonName);

            if (addonClass == null) {
                throw new IOException(
                        "Unknown addon class: " + addonName
                );
            }

            try {
                Addon addon = addonClass
                        .getDeclaredConstructor()
                        .newInstance();

                addon.volumeBox = this;
                addon.fromBytes(buf);

                newAddons.put(slot, addon);

            } catch (InstantiationException
                    | IllegalAccessException
                    | InvocationTargetException
                    | NoSuchMethodException exception) {
                throw new IOException(
                        "Failed to deserialize addon: " + addonName,
                        exception
                );
            }
        }

        // Remove addons that are no longer present.
        addons.entrySet().removeIf(entry -> {
            if (!newAddons.containsKey(entry.getKey())) {
                entry.getValue().onRemoved();
                return true;
            }

            return false;
        });

        // Update existing addon instances, preserving their identity.
        for (Map.Entry<EnumAddonSlot, Addon> entry
                : newAddons.entrySet()) {

            EnumAddonSlot slot = entry.getKey();
            Addon receivedAddon = entry.getValue();

            Addon existingAddon = addons.get(slot);

            if (existingAddon == null
                    || existingAddon.getClass() != receivedAddon.getClass()) {

                if (existingAddon != null) {
                    existingAddon.onRemoved();
                }

                addons.put(slot, receivedAddon);
                receivedAddon.onAdded();

            } else {
                PacketBufferBC updateBuffer =
                        new PacketBufferBC(Unpooled.buffer());

                try {
                    receivedAddon.toBytes(updateBuffer);
                    existingAddon.fromBytes(updateBuffer);
                } finally {
                    updateBuffer.release();
                }
            }
        }

        locks.clear();

        int lockCount = buf.readInt();

        if (lockCount < 0 || lockCount > 4096) {
            throw new IOException(
                    "Invalid lock count: " + lockCount
            );
        }

        for (int i = 0; i < lockCount; i++) {
            Lock lock = new Lock();
            lock.fromBytes(buf);
            locks.add(lock);
        }
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj
                || (obj != null
                && getClass() == obj.getClass()
                && id.equals(((VolumeBox) obj).id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
