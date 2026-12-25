
package dragonshoard.misc.pipes.stripes;

import dragonshoard.api.pipes.IStripesActivator;
import dragonshoard.api.pipes.IStripesHandlerItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public enum StripesHandlerHoe implements IStripesHandlerItem {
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
        if (!(stack.getItem() instanceof HoeItem)) {
            return false;
        }

        if (level.isClientSide) {
            return false;
        }

        BlockPos targetPos = pos.relative(direction);

        InteractionResult result = useHoe(
                level,
                player,
                stack,
                targetPos
        );

        if (result != InteractionResult.PASS) {
            return true;
        }

        if (direction != Direction.UP) {
            result = useHoe(
                    level,
                    player,
                    stack,
                    targetPos.below()
            );

            if (result != InteractionResult.PASS) {
                return true;
            }
        }

        return false;
    }

    private InteractionResult useHoe(
            Level level,
            Player player,
            ItemStack stack,
            BlockPos pos
    ) {
        BlockHitResult hit = new BlockHitResult(
                Vec3.atCenterOf(pos),
                Direction.UP,
                pos,
                false
        );

        return stack.useOn(
                new UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND, hit)
        );
    }
}
