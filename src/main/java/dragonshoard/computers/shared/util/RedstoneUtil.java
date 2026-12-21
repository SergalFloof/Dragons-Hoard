package dragonshoard.computers.shared.util;

import dragonshoard.computers.DragonsComputers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

public class RedstoneUtil
{
    public static int getRedstoneOutput(
        Level world,
        BlockPos pos,
        Direction side
    )
    {
        int power = 0;

        BlockState state = world.getBlockState(pos);
        Block block = state.getBlock();

        if (!state.isAir())
        {
            if (block == Blocks.REDSTONE_WIRE)
            {
                if (side != Direction.UP)
                {
                    power = state.getValue(RedStoneWireBlock.POWER);
                }
                else
                {
                    power = 0;
                }
            }
            else if (state.isSignalSource())
            {
                power = state.getSignal(
                    world,
                    pos,
                    side.getOpposite()
                );
            }

            if (state.isRedstoneConductor(world, pos))
            {
                for (Direction testSide : Direction.values())
                {
                    if (testSide != side)
                    {
                        BlockPos testPos = pos.relative(testSide);
                        BlockState neighbour = world.getBlockState(testPos);

                        if (neighbour.isSignalSource())
                        {
                            power = Math.max(
                                power,
                                neighbour.getDirectSignal(
                                    world,
                                    testPos,
                                    testSide.getOpposite()
                                )
                            );
                        }
                    }
                }
            }
        }

        return power;
    }

    public static int getBundledRedstoneOutput(
        Level world,
        BlockPos pos,
        Direction side
    )
    {
        int signal = DragonsComputers.getBundledRedstoneOutput(
            world,
            pos,
            side
        );

        if (signal >= 0)
        {
            return signal;
        }

        return 0;
    }

    public static void propagateRedstoneOutput(
        Level world,
        BlockPos pos,
        Direction side
    )
    {
        // Propagate ordinary output.
        BlockState blockState = world.getBlockState(pos);

        BlockPos neighbourPos = pos.relative(side);
        BlockState neighbour = world.getBlockState(neighbourPos);

        if (!neighbour.isAir())
        {
            world.neighborChanged(
                neighbourPos,
                blockState.getBlock(),
                pos
            );

            if (neighbour.isRedstoneConductor(world, neighbourPos))
            {
                world.updateNeighborsAtExceptFromFacing(
                    neighbourPos,
                    blockState.getBlock(),
                    side.getOpposite()
                );
            }
        }
    }
}