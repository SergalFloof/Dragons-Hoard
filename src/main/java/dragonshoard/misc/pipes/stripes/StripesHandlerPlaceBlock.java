
package dragonshoard.misc.pipes.stripes;

import dragonshoard.api.pipes.IStripesActivator;
import dragonshoard.api.pipes.IStripesHandlerItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public enum StripesHandlerPlaceBlock implements IStripesHandlerItem {
    INSTANCE;

    @Override
    public boolean handle(
            Level level,
            BlockPos pos,
            Direction direction,
            ItemStack stack,
            Player player,
            IStripesActivator activator
    ) {
        if (!(stack.getItem() instanceof BlockItem)) {
            return false;
        }

        BlockPos targetPos = pos.relative(direction);

        if (!level.isEmptyBlock(targetPos)) {
            return false;
        }

        BlockHitResult hitResult = new BlockHitResult(
                Vec3.atCenterOf(targetPos),
                direction,
                targetPos,
                false
        );

        InteractionResult result = stack.useOn(
                new UseOnContext(
                        player,
                        InteractionHand.MAIN_HAND,
                        hitResult
                )
        );

        return result.consumesAction();
    }
}
