
package dragonshoard.core.block;

import java.util.EnumMap;
import java.util.Map;

import dragonshoard.api.blocks.ICustomRotationHandler;
import dragonshoard.api.properties.BuildCraftProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class BlockMarkerBase
        extends BlockBCTile_Neptune
        implements ICustomRotationHandler {

    private static final DirectionProperty FACING =
            BuildCraftProperties.BLOCK_FACING_6;

    private static final BooleanProperty ACTIVE =
            BuildCraftProperties.ACTIVE;

    private static final Map<Direction, VoxelShape> BOUNDING_BOXES =
            new EnumMap<>(Direction.class);

    static {
        double halfWidth = 0.1D;
        double height = 0.65D;

        double near = 0.5D - halfWidth;
        double far = 0.5D + halfWidth;
        double inset = 1.0D - height;

        BOUNDING_BOXES.put(
                Direction.DOWN,
                createMarkerShape(near, inset, near, far, 1.0D, far)
        );
        BOUNDING_BOXES.put(
                Direction.UP,
                createMarkerShape(near, 0.0D, near, far, height, far)
        );
        BOUNDING_BOXES.put(
                Direction.SOUTH,
                createMarkerShape(near, near, 0.0D, far, far, height)
        );
        BOUNDING_BOXES.put(
                Direction.NORTH,
                createMarkerShape(near, near, inset, far, far, 1.0D)
        );
        BOUNDING_BOXES.put(
                Direction.EAST,
                createMarkerShape(0.0D, near, near, height, far, far)
        );
        BOUNDING_BOXES.put(
                Direction.WEST,
                createMarkerShape(inset, near, near, 1.0D, far, far)
        );
    }

    private static VoxelShape createMarkerShape(
            double minX,
            double minY,
            double minZ,
            double maxX,
            double maxY,
            double maxZ
    ) {
        return Shapes.create(
                new AABB(minX, minY, minZ, maxX, maxY, maxZ)
        );
    }

    public BlockMarkerBase(Properties properties, String id) {
        super(properties.strength(0.25F), id);

        registerDefaultState(
                defaultBlockState()
                        .setValue(FACING, Direction.UP)
                        .setValue(ACTIVE, false)
        );
    }

    @Override
    public void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder
    ) {
        builder.add(FACING, ACTIVE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(
                FACING,
                context.getClickedFace()
        );
    }

    @Override
    public VoxelShape getVisualShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return BOUNDING_BOXES.get(state.getValue(FACING));
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return BOUNDING_BOXES.get(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return BOUNDING_BOXES.get(state.getValue(FACING));
    }

    @Override
    public boolean isCollisionShapeFullBlock(
            BlockState state,
            BlockGetter level,
            BlockPos pos
    ) {
        return false;
    }

    @Override
    public boolean canSurvive(
            BlockState state,
            LevelReader level,
            BlockPos pos
    ) {
        Direction attachedSide = state.getValue(FACING);
        BlockPos supportPos = pos.relative(attachedSide.getOpposite());

        return level.getBlockState(supportPos).isFaceSturdy(
                level,
                supportPos,
                attachedSide
        );
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighborBlock,
            BlockPos neighborPos,
            boolean isMoving
    ) {
        super.neighborChanged(
                state, level, pos, neighborBlock, neighborPos, isMoving
        );

        if (!canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public InteractionResult attemptRotation(
            Level level,
            BlockPos pos,
            BlockState state,
            Direction sideWrenched
    ) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        Direction facing = state.getValue(FACING);

        if (facing.getAxis() == sideWrenched.getAxis()) {
            return InteractionResult.PASS;
        }

        Direction rotated = facing.getClockWise(sideWrenched.getAxis());

        level.setBlock(
                pos,
                state.setValue(FACING, rotated),
                Block.UPDATE_ALL
        );

        return InteractionResult.SUCCESS;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
