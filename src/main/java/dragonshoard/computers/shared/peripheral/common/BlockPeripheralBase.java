package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.shared.common.BlockDirectional;
import dragonshoard.computers.shared.common.TileGeneric;
import dragonshoard.computers.shared.peripheral.PeripheralType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BlockPeripheralBase extends BlockDirectional
{
    protected BlockPeripheralBase()
    {
        super(
            BlockBehaviour.Properties.of()
                .strength(1.5F, 6.0F)
                .sound(SoundType.STONE)
        );
    }

    protected abstract BlockState getDefaultBlockState(
        PeripheralType type,
        Direction placedSide
    );
    
    

    protected abstract PeripheralType getPeripheralType(int damage);

    protected abstract PeripheralType getPeripheralType(BlockState state);

    protected TilePeripheralBase createTile(PeripheralType type)
    {
        throw new UnsupportedOperationException(
            "This peripheral requires position-aware BlockEntity creation."
        );
    }
    
    @Override
    protected final TileGeneric createTile(
        BlockPos pos,
        BlockState state
    )
    {
        return createTile(
            getPeripheralType(state),
            pos,
            state
        );
    }

    protected TilePeripheralBase createTile(
        PeripheralType type,
        BlockPos pos,
        BlockState state
    )
    {
        return createTile(type);
    }

    @Override
    protected final BlockState getDefaultBlockState(int damage, Direction placedSide)
    {
        return getDefaultBlockState(
            getPeripheralType(damage),
            placedSide
        );
    }

    @Override
    protected final TileGeneric createTile(BlockState state)
    {
        return createTile(getPeripheralType(state));
    }

    public final PeripheralType getPeripheralType(BlockGetter level, BlockPos pos)
    {
        return getPeripheralType(level.getBlockState(pos));
    }
}