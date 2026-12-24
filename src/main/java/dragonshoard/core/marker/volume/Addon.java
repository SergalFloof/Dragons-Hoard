
package dragonshoard.core.marker.volume;

import java.io.IOException;

import dragonshoard.core.network.PacketBufferBC;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class Addon {

    public VolumeBox volumeBox;

    @OnlyIn(Dist.CLIENT)
    public abstract IFastAddonRenderer<? extends Addon> getRenderer();

    public EnumAddonSlot getSlot() {
        return volumeBox.addons.entrySet().stream()
                .filter(slotAddon -> slotAddon.getValue() == this)
                .findFirst()
                .orElseThrow(IllegalStateException::new)
                .getKey();
    }

    public AABB getBoundingBox() {
        return getSlot().getBoundingBox(volumeBox);
    }

    @SuppressWarnings("WeakerAccess")
    public boolean canBePlaceInto(VolumeBox volumeBox) {
        return !(this instanceof ISingleAddon
                && volumeBox.addons.values().stream()
                        .anyMatch(addon -> addon.getClass() == getClass()));
    }

    public void onAdded() {
    }

    public void onRemoved() {
    }

    public void onVolumeBoxSizeChange() {
    }

    public void onPlayerRightClick(Player player) {
    }

    public abstract CompoundTag writeToNBT(CompoundTag nbt);

    public abstract void readFromNBT(CompoundTag nbt);

    public void postReadFromNbt() {
    }

    public abstract void toBytes(PacketBufferBC buf);

    public abstract void fromBytes(PacketBufferBC buf) throws IOException;
}
