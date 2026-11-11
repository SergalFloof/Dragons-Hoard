
package dragonshoard.forestry.sorting.blocks;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.blocks.BlockForestry;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.sorting.tiles.TileGeneticFilter;

public class BlockGeneticFilter extends BlockForestry {

    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");

    private static final VoxelShape BOX_CENTER =
            Shapes.box(0.3125, 0.3125, 0.3125, 0.6875, 0.6875, 0.6875);

    private static final VoxelShape[] BOX_FACES = {
            Shapes.box(0.25, 0, 0.25, 0.75, 0.3125, 0.75),
            Shapes.box(0.25, 0.6875, 0.25, 0.75, 1, 0.75),
            Shapes.box(0.25, 0.25, 0, 0.75, 0.75, 0.3125),
            Shapes.box(0.25, 0.25, 0.6875, 0.75, 0.75, 1),
            Shapes.box(0, 0.25, 0.25, 0.3125, 0.75, 0.75),
            Shapes.box(0.6875, 0.25, 0.25, 1, 0.75, 0.75)
    };

    private final Supplier<BlockEntityType<TileGeneticFilter>> tileType;

    public BlockGeneticFilter(
            Supplier<BlockEntityType<TileGeneticFilter>> tileType) {
        super(
                BlockBehaviour.Properties.of()
                        .strength(0.25F, 3.0F)
                        .noOcclusion()
        );

        this.tileType = tileType;

        registerDefaultState(
                stateDefinition.any()
                        .setValue(NORTH, false)
                        .setValue(EAST, false)
                        .setValue(SOUTH, false)
                        .setValue(WEST, false)
                        .setValue(UP, false)
                        .setValue(DOWN, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileGeneticFilter(tileType.get(), pos, state);
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {

        TileGeneticFilter tile = TileUtil.getTile(
                level,
                pos,
                TileGeneticFilter.class
        );

        if (tile == null || !TileUtil.isUsableByPlayer(player, tile)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            tile.openGui(player, player.getItemInHand(hand));
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return getFilterShape(level, pos);
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return getFilterShape(level, pos);
    }

    private VoxelShape getFilterShape(BlockGetter level, BlockPos pos) {
        VoxelShape shape = BOX_CENTER;

        TileGeneticFilter filter = TileUtil.getTile(
                level,
                pos,
                TileGeneticFilter.class
        );

        if (filter == null) {
            return shape;
        }

        for (Direction direction : Direction.values()) {
            if (filter.isConnected(direction)) {
                shape = Shapes.or(shape, BOX_FACES[direction.ordinal()]);
            }
        }

        return shape;
    }

    @Override
    public int getLightBlock(
            BlockState state,
            BlockGetter level,
            BlockPos pos) {
        return 0;
    }

    @Override
    public boolean propagatesSkylightDown(
            BlockState state,
            BlockGetter level,
            BlockPos pos) {
        return true;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        // The item model is supplied by the block's model JSON.
    }
}
