package dragonshoard.computers.shared.peripheral.lan;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockLANWire extends Block
{
    public static class Properties
    {
        public static final IntegerProperty TYPE =
            IntegerProperty.create("type", 0, 15);

        public static final BooleanProperty NORTH =
            BooleanProperty.create("north");
        public static final BooleanProperty SOUTH =
            BooleanProperty.create("south");
        public static final BooleanProperty EAST =
            BooleanProperty.create("east");
        public static final BooleanProperty WEST =
            BooleanProperty.create("west");
        public static final BooleanProperty UP =
            BooleanProperty.create("up");
        public static final BooleanProperty DOWN =
            BooleanProperty.create("down");
    }

    private static final double MIN = 6.0 / 16.0;
    private static final double MAX = 10.0 / 16.0;

    public BlockLANWire()
    {
        super(
            BlockBehaviour.Properties.of()
                .strength(0.2F)
                .noOcclusion()
        );

        registerDefaultState(defaultBlockState()
            .setValue(Properties.TYPE, 0)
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
        StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(
            Properties.TYPE,
            Properties.NORTH,
            Properties.SOUTH,
            Properties.EAST,
            Properties.WEST,
            Properties.UP,
            Properties.DOWN
        );
    }

    private boolean connects(
    	    BlockState state,
    	    BlockGetter world,
    	    BlockPos pos,
    	    Direction direction)
    	{
    	    BlockPos neighbourPos = pos.relative(direction);
    	    BlockState neighbour = world.getBlockState(neighbourPos);

    	    // Connect to another wire of the same type.
    	    if (neighbour.getBlock() == this)
    	    {
    	        return neighbour.getValue(Properties.TYPE)
    	            .equals(state.getValue(Properties.TYPE));
    	    }

    	 // Type 0 wires connect to LAN NICs on any side.
    	    if (state.getValue(Properties.TYPE) == 0
    	        && world.getBlockEntity(neighbourPos) instanceof TileLANNIC)
    	    {
    	        return true;
    	    }

    	    return false;
    	}

    public BlockState getConnectionState(
        BlockState state,
        BlockGetter world,
        BlockPos pos)
    {
        return state
            .setValue(Properties.NORTH,
                connects(state, world, pos, Direction.NORTH))
            .setValue(Properties.SOUTH,
                connects(state, world, pos, Direction.SOUTH))
            .setValue(Properties.EAST,
                connects(state, world, pos, Direction.EAST))
            .setValue(Properties.WEST,
                connects(state, world, pos, Direction.WEST))
            .setValue(Properties.UP,
                connects(state, world, pos, Direction.UP))
            .setValue(Properties.DOWN,
                connects(state, world, pos, Direction.DOWN));
    }

    @Override
    public void onPlace(
        BlockState state,
        Level level,
        BlockPos pos,
        BlockState oldState,
        boolean isMoving)
    {
        super.onPlace(state, level, pos, oldState, isMoving);

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            WorldNetworkData.getForWorld(serverLevel)
            .addCable(pos, state.getValue(Properties.TYPE));
        }
    }

    @Override
    public BlockState updateShape(
        BlockState state,
        Direction direction,
        BlockState neighbourState,
        LevelAccessor level,
        BlockPos pos,
        BlockPos neighbourPos)
    {
        state = super.updateShape(
            state,
            direction,
            neighbourState,
            level,
            pos,
            neighbourPos
        );

        return getConnectionState(state, level, pos);
    }

    @Override
    public void onRemove(
        BlockState state,
        Level level,
        BlockPos pos,
        BlockState newState,
        boolean isMoving)
    {
    	if (!level.isClientSide
    		    && level instanceof ServerLevel serverLevel
    		    && !state.is(newState.getBlock())) {
    		    WorldNetworkData.getForWorld(serverLevel).removeCable(pos);
    		}

        super.onRemove(state, level, pos, newState, isMoving);
    }

    private VoxelShape makeShape(BlockState state)
    {
        VoxelShape shape = Shapes.box(
            MIN, MIN, MIN,
            MAX, MAX, MAX
        );

        if (state.getValue(Properties.NORTH))
            shape = Shapes.or(shape,
                Shapes.box(MIN, MIN, 0, MAX, MAX, MIN));

        if (state.getValue(Properties.SOUTH))
            shape = Shapes.or(shape,
                Shapes.box(MIN, MIN, MAX, MAX, MAX, 1));

        if (state.getValue(Properties.EAST))
            shape = Shapes.or(shape,
                Shapes.box(MAX, MIN, MIN, 1, MAX, MAX));

        if (state.getValue(Properties.WEST))
            shape = Shapes.or(shape,
                Shapes.box(0, MIN, MIN, MIN, MAX, MAX));

        if (state.getValue(Properties.UP))
            shape = Shapes.or(shape,
                Shapes.box(MIN, MAX, MIN, MAX, 1, MAX));

        if (state.getValue(Properties.DOWN))
            shape = Shapes.or(shape,
                Shapes.box(MIN, 0, MIN, MAX, MIN, MAX));

        return shape;
    }

    @Override
    public VoxelShape getShape(
        BlockState state,
        BlockGetter world,
        BlockPos pos,
        CollisionContext context)
    {
        return makeShape(state);
    }

    @Override
    public VoxelShape getCollisionShape(
        BlockState state,
        BlockGetter world,
        BlockPos pos,
        CollisionContext context)
    {
        return Shapes.empty();
    }
    
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockState state = defaultBlockState();

        BlockPos placementPos = context.getClickedPos();

        return getConnectionState(
            state,
            context.getLevel(),
            placementPos
        );
    }

    @Override
    public VoxelShape getOcclusionShape(
        BlockState state,
        BlockGetter world,
        BlockPos pos)
    {
        return Shapes.empty();
    }
    
    @Override
    public List<ItemStack> getDrops(
        BlockState state,
        LootParams.Builder builder)
    {
        int type = state.getValue(Properties.TYPE);

        return List.of(
            ((ItemLANWire) asItem()).create(type, 1)
        );
    }

    @Override
    public ItemStack getCloneItemStack(
        BlockState state,
        HitResult target,
        BlockGetter level,
        BlockPos pos,
        Player player)
    {
        int type = state.getValue(Properties.TYPE);

        return ((ItemLANWire) asItem()).create(type, 1);
    }
    
    
}