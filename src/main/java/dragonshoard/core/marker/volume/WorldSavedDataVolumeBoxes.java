package dragonshoard.core.marker.volume;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import dragonshoard.core.network.MessageManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;

public class WorldSavedDataVolumeBoxes extends SavedData {
    private static final String DATA_NAME = "buildcraft_volume_boxes";

    private final ServerLevel world;
    public final List<VolumeBox> volumeBoxes = new ArrayList<>();

    private WorldSavedDataVolumeBoxes(ServerLevel world) {
        this.world = world;
    }

    private WorldSavedDataVolumeBoxes(ServerLevel world, CompoundTag tag) {
        this.world = world;

        ListTag boxes = tag.getList("volumeBoxes", Tag.TAG_COMPOUND);

        for (int i = 0; i < boxes.size(); i++) {
            volumeBoxes.add(new VolumeBox(world, boxes.getCompound(i)));
        }
    }

    public VolumeBox getVolumeBoxAt(BlockPos pos) {
        return volumeBoxes.stream()
            .filter(volumeBox -> volumeBox.box.contains(pos))
            .findFirst()
            .orElse(null);
    }

    public void addVolumeBox(BlockPos pos) {
        volumeBoxes.add(new VolumeBox(world, pos));
        setDirty();
    }

    public VolumeBox getVolumeBoxFromId(UUID id) {
        return volumeBoxes.stream()
            .filter(volumeBox -> volumeBox.id.equals(id))
            .findFirst()
            .orElse(null);
    }

    public VolumeBox getCurrentEditing(Player player) {
        return volumeBoxes.stream()
            .filter(volumeBox -> volumeBox.isEditingBy(player))
            .findFirst()
            .orElse(null);
    }

    public void tick() {
        boolean dirty = false;

        for (VolumeBox volumeBox : volumeBoxes) {
            if (volumeBox.isEditing()) {
                Player player = volumeBox.getPlayer(world);

                if (player == null) {
                    volumeBox.pauseEditing();
                    dirty = true;
                } else {
                    AABB oldAabb = volumeBox.box.getBoundingBox();

                    volumeBox.box.reset();

                    BlockPos held = volumeBox.getHeld();
                    if (held != null) {
                        volumeBox.box.extendToEncompass(held);
                    }

                    BlockPos lookingAt = BlockPos.containing(
                        player.getEyePosition().add(
                            player.getLookAngle().scale(volumeBox.getDist())
                        )
                    );

                    volumeBox.box.extendToEncompass(lookingAt);

                    if (!volumeBox.box.getBoundingBox().equals(oldAabb)) {
                        dirty = true;
                    }
                }
            }

            if (volumeBox.locks.removeIf(lock -> !lock.cause.stillWorks(world))) {
                dirty = true;
            }
        }

        if (dirty) {
            setDirty();
        }
    }

    @Override
    public void setDirty() {
        super.setDirty();

        MessageVolumeBoxes message = new MessageVolumeBoxes(volumeBoxes);

        for (ServerPlayer player : world.players()) {
            MessageManager.sendTo(message, player);
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag boxes = new ListTag();

        for (VolumeBox volumeBox : volumeBoxes) {
            boxes.add(volumeBox.writeToNBT());
        }

        tag.put("volumeBoxes", boxes);
        return tag;
    }

    public static WorldSavedDataVolumeBoxes get(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            throw new IllegalArgumentException(
                "Tried to create a world saved data instance on the client!"
            );
        }

        return serverLevel.getDataStorage().computeIfAbsent(
            tag -> new WorldSavedDataVolumeBoxes(serverLevel, tag),
            () -> new WorldSavedDataVolumeBoxes(serverLevel),
            DATA_NAME
        );
    }
}