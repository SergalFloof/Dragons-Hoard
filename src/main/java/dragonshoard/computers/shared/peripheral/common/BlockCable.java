package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.shared.peripheral.PeripheralType;
import dragonshoard.computers.shared.peripheral.modem.TileCable;
import dragonshoard.computers.shared.registry.BlockEntityRegistration;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import dragonshoard.computers.shared.registry.BlockRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public class BlockCable extends BlockPeripheralBase
{
    public static class Properties
    {
        public static final EnumProperty<BlockCableModemVariant> MODEM =
            EnumProperty.create("modem", BlockCableModemVariant.class);

        public static final BooleanProperty CABLE = BooleanProperty.create("cable");

        public static final BooleanProperty NORTH = BooleanProperty.create("north");
        public static final BooleanProperty SOUTH = BooleanProperty.create("south");
        public static final BooleanProperty EAST = BooleanProperty.create("east");
        public static final BooleanProperty WEST = BooleanProperty.create("west");
        public static final BooleanProperty UP = BooleanProperty.create("up");
        public static final BooleanProperty DOWN = BooleanProperty.create("down");
    }

    public BlockCable()
    {
        super();

        registerDefaultState(defaultBlockState()
            .setValue(Properties.MODEM, BlockCableModemVariant.None)
            .setValue(Properties.CABLE, true)
            .setValue(Properties.NORTH, false)
            .setValue(Properties.SOUTH, false)
            .setValue(Properties.EAST, false)
            .setValue(Properties.WEST, false)
            .setValue(Properties.UP, false)
            .setValue(Properties.DOWN, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(
        StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder)
    {
        builder.add(
            Properties.MODEM,
            Properties.CABLE,
            Properties.NORTH,
            Properties.SOUTH,
            Properties.EAST,
            Properties.WEST,
            Properties.UP,
            Properties.DOWN
        );
    }

    public static boolean isCable(BlockGetter world, BlockPos pos)
    {
        BlockState state = world.getBlockState(pos);

        if (state.getBlock() == BlockRegistration.CABLE.get())
        {
            switch (BlockRegistration.CABLE.get().getPeripheralType(state))
            {
                case Cable:
                case WiredModemWithCable:
                    return true;

                default:
                    return false;
            }
        }

        return false;
    }

    @Override
    public BlockState getDefaultBlockState(PeripheralType type, Direction placedSide)
    {
        switch (type)
        {
            case Cable:
                return defaultBlockState()
                    .setValue(Properties.CABLE, true)
                    .setValue(Properties.MODEM, BlockCableModemVariant.None);

            case WiredModemWithCable:
                return defaultBlockState()
                    .setValue(Properties.CABLE, true)
                    .setValue(
                        Properties.MODEM,
                        BlockCableModemVariant.fromFacing(placedSide.getOpposite())
                    );

            case WiredModem:
            default:
                return defaultBlockState()
                    .setValue(Properties.CABLE, false)
                    .setValue(
                        Properties.MODEM,
                        BlockCableModemVariant.fromFacing(placedSide.getOpposite())
                    );
        }
    }

    private boolean doesConnect(
        BlockState state,
        BlockGetter world,
        BlockPos pos,
        Direction direction)
    {
        if (!state.getValue(Properties.CABLE))
        {
            return false;
        }

        if (state.getValue(Properties.MODEM).getFacing() == direction)
        {
            return true;
        }

        return isCable(world, pos.relative(direction));
    }

    /**
     * Calculates the six connection properties for the cable.
     * Call this when building the model state or model data.
     */
    public BlockState getConnectionState(
        BlockState state,
        BlockGetter world,
        BlockPos pos)
    {
        state = state
            .setValue(Properties.NORTH, doesConnect(state, world, pos, Direction.NORTH))
            .setValue(Properties.SOUTH, doesConnect(state, world, pos, Direction.SOUTH))
            .setValue(Properties.EAST, doesConnect(state, world, pos, Direction.EAST))
            .setValue(Properties.WEST, doesConnect(state, world, pos, Direction.WEST))
            .setValue(Properties.UP, doesConnect(state, world, pos, Direction.UP))
            .setValue(Properties.DOWN, doesConnect(state, world, pos, Direction.DOWN));

        return state;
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

        // A newly placed cable does not receive its own neighbour update.
        // Calculate its connections immediately so the first segment renders
        // correctly, including when placed beside an existing cable.
        if (!level.isClientSide)
        {
            BlockState connectedState =
                getConnectionState(state, level, pos);

            if (connectedState != state)
            {
                level.setBlock(pos, connectedState, 2);
            }
        }
    }

    @Override
    public BlockState updateShape(
        BlockState state,
        Direction direction,
        BlockState neighbourState,
        LevelAccessor level,
        BlockPos pos,
        BlockPos neighbourPos
    )
    {
        state = super.updateShape(
            state,
            direction,
            neighbourState,
            level,
            pos,
            neighbourPos
        );

        // Recalculate whenever a neighbouring block is placed or removed.
        return getConnectionState(state, level, pos);
    }

    /**
     * Applies the modem animation variant.
     * Animation values: 0 = off, 1 = on,
     * 2 = off with peripheral, 3 = on with peripheral.
     */
    public BlockState getAnimatedState(BlockState state, int animation)
    {
        BlockCableModemVariant modem = state.getValue(Properties.MODEM);

        if (modem == BlockCableModemVariant.None)
        {
            return state;
        }

        int facingIndex = modem.getFacing().get3DDataValue();
        int variantIndex = 1 + (6 * animation) + facingIndex;

        BlockCableModemVariant[] variants = BlockCableModemVariant.values();

        if (variantIndex < 1 || variantIndex >= variants.length)
        {
            variantIndex = 1 + facingIndex;
        }

        return state.setValue(Properties.MODEM, variants[variantIndex]);
    }

    @Override
    public PeripheralType getPeripheralType(BlockState state)
    {
        boolean cable = state.getValue(Properties.CABLE);
        BlockCableModemVariant modem = state.getValue(Properties.MODEM);

        if (cable && modem != BlockCableModemVariant.None)
        {
            return PeripheralType.WiredModemWithCable;
        }

        if (modem != BlockCableModemVariant.None)
        {
            return PeripheralType.WiredModem;
        }

        return PeripheralType.Cable;
    }

    @Override
    protected PeripheralType getPeripheralType(int damage)
    {
        return damage == 1
            ? PeripheralType.WiredModem
            : PeripheralType.Cable;
    }

    @Override
    protected TilePeripheralBase createTile(
        PeripheralType type,
        BlockPos pos,
        BlockState state
    )
    {
        return new TileCable(
            BlockEntityRegistration.CABLE.get(),
            pos,
            state
        );
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level,
        BlockState state,
        BlockEntityType<T> type
    )
    {
        if (type == BlockEntityRegistration.CABLE.get())
        {
            return (tickLevel, pos, blockState, blockEntity) ->
            {
                if (!tickLevel.isClientSide && blockEntity instanceof TileCable cable)
                {
                    cable.tick();
                }
            };
        }

        return null;
    }

    /**
     * Cables and mounted modems occupy only a small part of their block space.
     * They must not hide the faces of full blocks placed next to them.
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
    public boolean skipRendering(
        BlockState state,
        BlockState adjacentState,
        Direction direction)
    {
        return false;
    }
}