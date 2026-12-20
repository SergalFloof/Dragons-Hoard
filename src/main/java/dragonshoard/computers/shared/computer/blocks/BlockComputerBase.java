package dragonshoard.computers.shared.computer.blocks;

import dragonshoard.computers.shared.common.BlockDirectional;
import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.computer.items.ItemComputerBase;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BlockComputerBase extends BlockDirectional
{
    public BlockComputerBase(BlockBehaviour.Properties properties)
    {
        super(properties);
    }

    @Override
    public void onPlace(
        BlockState state,
        Level level,
        BlockPos pos,
        BlockState oldState,
        boolean isMoving
    )
    {
        super.onPlace(state, level, pos, oldState, isMoving);
        updateInput(level, pos);
    }

    @Override
    public void setDirection(Level level, BlockPos pos, Direction dir)
    {
        super.setDirection(level, pos, dir);
        updateInput(level, pos);
    }

    @Override
    protected final BlockState getDefaultBlockState(
        ItemStack stack,
        Direction placedSide)
    {
        Item item = asItem();

        if (!(item instanceof ItemComputerBase computerItem))
        {
            throw new IllegalStateException(
                "Computer block is missing its ItemComputerBase item."
            );
        }

        return getDefaultBlockState(
            computerItem.getFamily(stack),
            placedSide
        );
    }

    protected abstract BlockState getDefaultBlockState(
        ComputerFamily family,
        Direction placedSide
    );

    protected abstract ComputerFamily getFamily(int damage);

    protected abstract ComputerFamily getFamily(BlockState state);

    protected abstract TileComputerBase createTile(
        BlockPos pos,
        BlockState state,
        ComputerFamily family
    );

    @Override
    protected final BlockState getDefaultBlockState(
        int damage,
        Direction placedSide
    )
    {
        Item item = asItem();

        if (!(item instanceof ItemComputerBase computerItem))
        {
            throw new IllegalStateException(
                "Computer block is missing its ItemComputerBase item."
            );
        }

        return getDefaultBlockState(
            computerItem.getFamily(damage),
            placedSide
        );
    }

    @Override
    protected final TileComputerBase createTile(
        BlockPos pos,
        BlockState state
    )
    {
        return createTile(pos, state, getFamily(state));
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level,
        BlockState state,
        net.minecraft.world.level.block.entity.BlockEntityType<T> type
    )
    {
        return (tickerLevel, pos, tickerState, blockEntity) ->
        {
            if (blockEntity instanceof TileComputerBase computerTile)
            {
                TileComputerBase.tick(
                    tickerLevel,
                    pos,
                    tickerState,
                    computerTile
                );
            }
        };
    }

    public final ComputerFamily getFamily(BlockGetter world, BlockPos pos)
    {
        return getFamily(world.getBlockState(pos));
    }

    protected void updateInput(BlockGetter world, BlockPos pos)
    {
        BlockEntity tile = world.getBlockEntity(pos);

        if (tile instanceof TileComputerBase computer)
        {
            computer.updateInput();
        }
    }
}