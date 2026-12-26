package dragonshoard.misc.tank.block;

import dragonshoard.api.pipes.core.ICustomPipeConnection;
import dragonshoard.api.properties.BuildCraftProperties;
import dragonshoard.misc.tank.tile.TileTank;
import dragonshoard.misc.tank.container.ContainerTank;
import dragonshoard.misc.tank.menu.TankMenus;
import dragonshoard.misc.tank.debug.TankDebug;
import dragonshoard.registry.BlockEntityReg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class BlockTank extends BaseEntityBlock
        implements ICustomPipeConnection, ITankBlockConnector {

    public static final BooleanProperty JOINED_BELOW =
            BuildCraftProperties.JOINED_BELOW;

    private static final VoxelShape SHAPE =
            Shapes.box(
                    2.0D / 16.0D,
                    0.0D,
                    2.0D / 16.0D,
                    14.0D / 16.0D,
                    1.0D,
                    14.0D / 16.0D
            );

    public BlockTank(BlockBehaviour.Properties properties) {
        super(properties);

        registerDefaultState(
                stateDefinition.any()
                        .setValue(JOINED_BELOW, false)
        );
    }

    public BlockTank() {
        this(
                BlockBehaviour.Properties.of()
                        .strength(2.0F, 3.0F)
                        .noOcclusion()
        );
    }

    // ---------------------------------------------------------------------
    // Block entity
    // ---------------------------------------------------------------------

    @Nullable
    @Override
    public BlockEntity newBlockEntity(
            BlockPos pos,
            BlockState state
    ) {
        return new TileTank(
                BlockEntityReg.TANK.get(),
                pos,
                state
        );
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        return createTickerHelper(
                type,
                BlockEntityReg.TANK.get(),
                (tickerLevel, pos, tickerState, tank) -> tank.tick()
        );
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TileTank tank)) {
            TankDebug.log("BLOCK use found no TileTank at " + pos
                    + ", blockEntity=" + blockEntity);
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        TankDebug.log("BLOCK use at " + pos
                + ", player=" + player.getName().getString()
                + ", hand=" + hand
                + ", held=" + player.getItemInHand(hand)
                + ", tank=" + tank.tank.getContentsString());

        // A fluid container takes priority over opening the GUI.
        // Ordinary right-clicking with a filled can/bucket should fill the tank.
        if (tank.tryEmptyContainer(player, hand)) {
            return InteractionResult.CONSUME;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            TankDebug.log("GUI open requested by " + player.getName().getString()
                    + " at " + pos
                    + ", tank=" + tank.tank.getContentsString());
            NetworkHooks.openScreen(
                    serverPlayer,
                    new SimpleMenuProvider(
                            (containerId, inventory, menuPlayer) ->
                                    new ContainerTank(
                                            containerId,
                                            inventory.player,
                                            tank
                                    ),
                            Component.translatable(
                                    state.getBlock().getDescriptionId()
                            )
                    ),
                    buffer -> buffer.writeBlockPos(pos)
            );
        }

        return InteractionResult.CONSUME;
    }

    // ---------------------------------------------------------------------
    // Block state
    // ---------------------------------------------------------------------

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder
    ) {
        builder.add(JOINED_BELOW);
    }

    @Override
    public BlockState getStateForPlacement(
            net.minecraft.world.item.context.BlockPlaceContext context
    ) {
        Level level = context.getLevel();
        BlockPos below = context.getClickedPos().below();

        boolean joined = level.getBlockState(below)
                .getBlock() instanceof ITankBlockConnector;

        return defaultBlockState().setValue(JOINED_BELOW, joined);
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            net.minecraft.world.level.LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos
    ) {
        if (direction == Direction.DOWN) {
            boolean joined =
                    neighborState.getBlock() instanceof ITankBlockConnector;

            return state.setValue(JOINED_BELOW, joined);
        }

        return super.updateShape(
                state,
                direction,
                neighborState,
                level,
                pos,
                neighborPos
        );
    }

    // ---------------------------------------------------------------------
    // Shape and rendering
    // ---------------------------------------------------------------------

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return SHAPE;
    }

    @Override
    public VoxelShape getOcclusionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos
    ) {
        return Shapes.empty();
    }

    @Override
    public boolean skipRendering(
            BlockState state,
            BlockState adjacentState,
            Direction direction
    ) {
        if (direction.getAxis().isVertical()
                && adjacentState.getBlock() instanceof ITankBlockConnector) {
            return true;
        }

        return super.skipRendering(
                state,
                adjacentState,
                direction
        );
    }

    // ---------------------------------------------------------------------
    // Comparator
    // ---------------------------------------------------------------------

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(
            BlockState state,
            Level level,
            BlockPos pos
    ) {
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof TileTank tank) {
            return tank.getComparatorLevel();
        }

        return 0;
    }

    // ---------------------------------------------------------------------
    // Pipe connection
    // ---------------------------------------------------------------------

    @Override
    public float getExtension(
            BlockAndTintGetter level,
            BlockPos pos,
            Direction direction,
            BlockState state
    ) {
        return direction.getAxis().isVertical()
                ? 0.0F
                : 2.0F / 16.0F;
    }
}