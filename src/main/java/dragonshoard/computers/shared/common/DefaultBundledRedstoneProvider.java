package dragonshoard.computers.shared.common;

import dragonshoard.computers.api.redstone.IBundledRedstoneProvider;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nonnull;

public class DefaultBundledRedstoneProvider implements IBundledRedstoneProvider
{
    public DefaultBundledRedstoneProvider()
    {
    }

    @Override
    public int getBundledRedstoneOutput(
        @Nonnull Level world,
        @Nonnull BlockPos pos,
        @Nonnull Direction side)
    {
        return getDefaultBundledRedstoneOutput(world, pos, side);
    }

    public static int getDefaultBundledRedstoneOutput(
        Level world,
        BlockPos pos,
        Direction side)
    {
        Block block = world.getBlockState(pos).getBlock();

        if (block instanceof BlockGeneric generic)
        {
            if (generic.getBundledRedstoneConnectivity(world, pos, side))
            {
                return generic.getBundledRedstoneOutput(world, pos, side);
            }
        }

        return -1;
    }
}