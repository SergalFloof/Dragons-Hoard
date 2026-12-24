
package dragonshoard.core.marker.volume;

import org.apache.commons.lang3.tuple.Pair;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;

import dragonshoard.core.item.ItemBC_Neptune;

public abstract class ItemAddon extends ItemBC_Neptune {

    public ItemAddon(String id) {
        super(id);
    }

    public abstract Addon createAddon();

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        Player player = context.getPlayer();

        if (player == null) {
            return InteractionResult.PASS;
        }

        if (world.isClientSide) {
            return InteractionResult.PASS;
        }

        WorldSavedDataVolumeBoxes volumeBoxes =
                WorldSavedDataVolumeBoxes.get(world);

        Pair<VolumeBox, EnumAddonSlot> selectingVolumeBoxAndSlot =
                EnumAddonSlot.getSelectingVolumeBoxAndSlot(
                        player,
                        volumeBoxes.volumeBoxes
                );

        VolumeBox volumeBox = selectingVolumeBoxAndSlot.getLeft();
        EnumAddonSlot slot = selectingVolumeBoxAndSlot.getRight();

        if (volumeBox != null
                && slot != null
                && !volumeBox.addons.containsKey(slot)) {

            Addon addon = createAddon();

            if (addon.canBePlaceInto(volumeBox)) {
                addon.volumeBox = volumeBox;
                volumeBox.addons.put(slot, addon);
                addon.onAdded();

                volumeBoxes.setDirty();

                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }
}
