package dragonshoard.computers.shared.peripheral.modem;

import dragonshoard.computers.shared.peripheral.PeripheralType;
import dragonshoard.computers.shared.peripheral.common.BlockPeripheralBase;
import dragonshoard.computers.shared.peripheral.common.TilePeripheralBase;
import dragonshoard.computers.shared.registry.BlockEntityRegistration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

public class BlockAdvancedModem extends BlockPeripheralBase
{
    public static class Properties
    {
        public static final DirectionProperty FACING =
            DirectionProperty.create("facing");

        public static final BooleanProperty ON =
            BooleanProperty.create("on");
    }

    public BlockAdvancedModem()
    {
        super();

        registerDefaultState(
            stateDefinition.any()
                .setValue(Properties.FACING, Direction.NORTH)
                .setValue(Properties.ON, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(
        StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder
    )
    {
        builder.add(Properties.FACING, Properties.ON);
    }

    @Override
    protected BlockState getDefaultBlockState(
        PeripheralType type,
        Direction placedSide
    )
    {
        return defaultBlockState().setValue(
            Properties.FACING,
            placedSide.getOpposite()
        );
    }

    @Override
    protected PeripheralType getPeripheralType(int damage)
    {
        return PeripheralType.AdvancedModem;
    }

    @Override
    protected PeripheralType getPeripheralType(BlockState state)
    {
        return PeripheralType.AdvancedModem;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level,
        BlockState state,
        BlockEntityType<T> type
    )
    {
        if (type == BlockEntityRegistration.ADVANCED_MODEM.get())
        {
            return (tickLevel, pos, blockState, blockEntity) ->
            {
                if (!tickLevel.isClientSide
                    && blockEntity instanceof TileAdvancedModem modem)
                {
                    modem.tick();
                }
            };
        }

        return null;
    }

    /**
     * The advanced modem is mounted against another block. Its thin model
     * must not occlude the supporting block's face or nearby block faces.
     */
    @Override
    public VoxelShape getOcclusionShape(
        BlockState state,
        BlockGetter level,
        BlockPos pos
    )
    {
        return Shapes.empty();
    }

    @Override
    protected TilePeripheralBase createTile(
        PeripheralType type,
        BlockPos pos,
        BlockState state
    )
    {
        return new TileAdvancedModem(pos, state);
    }
}