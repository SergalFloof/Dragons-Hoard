package dragonshoard.misc.pipes.stripes;

import java.util.List;

import dragonshoard.api.pipes.IStripesActivator;
import dragonshoard.api.pipes.IStripesHandlerItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.IForgeShearable;

public enum StripesHandlerShears implements IStripesHandlerItem {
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
        if (!(stack.getItem() instanceof ShearsItem)) {
            return false;
        }

        if (level.isClientSide) {
            return false;
        }

        BlockPos targetPos = pos.relative(direction);

        if (!(level.getBlockState(targetPos).getBlock() instanceof IForgeShearable shearable)) {
            return false;
        }

        if (!shearable.isShearable(stack, level, targetPos)) {
            return false;
        }

        List<ItemStack> drops = shearable.onSheared(
                player,
                stack,
                level,
                targetPos,
                0
        );

        level.setBlock(
                targetPos,
                net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
                11
        );

        stack.hurtAndBreak(
                1,
                player,
                entity -> entity.broadcastBreakEvent(
                        net.minecraft.world.InteractionHand.MAIN_HAND
                )
        );

        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                activator.sendItem(drop, direction);
            }
        }

        return true;
    }
}