package dragonshoard.computers.shared.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;

public abstract class BlockDirectional extends BlockGeneric
{
    protected BlockDirectional(BlockBehaviour.Properties properties)
    {
        super(properties);
    }

    public Direction getDirection(BlockGetter world, BlockPos pos)
    {
        BlockEntity tile = world.getBlockEntity(pos);

        if (tile instanceof IDirectionalTile directional)
        {
            return directional.getDirection();
        }

        return Direction.NORTH;
    }

    public void setDirection(Level world, BlockPos pos, Direction dir)
    {
        BlockEntity tile = world.getBlockEntity(pos);

        if (tile instanceof IDirectionalTile directional)
        {
            directional.setDirection(dir);
        }
    }
}