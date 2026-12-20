
package dragonshoard.arboretum.core.items;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class ItemFertilizer extends ItemForestry {

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack heldItem = context.getItemInHand();

        if (!context.getPlayer().mayUseItemAt(
                pos.relative(context.getClickedFace()),
                context.getClickedFace(),
                heldItem
        )) {
            return InteractionResult.FAIL;
        }

        if (BoneMealItem.applyBonemeal(heldItem, level, pos, context.getPlayer())) {
            if (!level.isClientSide) {
                level.levelEvent(2005, pos, 0);
            }

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}
