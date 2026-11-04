package dragonshoard.ae2.block;

import appeng.block.AEBaseEntityBlock;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.util.InteractionUtil;
import dragonshoard.ae2.entity.BECrystalGrowth;
import dragonshoard.ae2.gui.crystalGrowth.CrystalGrowthMenu;
import dragonshoard.registry.AE2;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import org.jetbrains.annotations.Nullable;

public class BlockCrystalGrowth extends AEBaseEntityBlock<BECrystalGrowth> {

    public static final BooleanProperty WORKING =
            BooleanProperty.create("working");

    public BlockCrystalGrowth(Properties settings) {
        super(settings);

        settings.requiresCorrectToolForDrops();

        this.registerDefaultState(
                this.defaultBlockState().setValue(WORKING, false)
        );
    }
    
    private static final VoxelShape NORTH =
            Block.box(0, 0, 0, 16, 16, 2);

    private static final VoxelShape SOUTH =
            Block.box(0, 0, 14, 16, 16, 16);

    private static final VoxelShape WEST =
            Block.box(0, 0, 2, 2, 16, 14);

    private static final VoxelShape EAST =
            Block.box(14, 0, 2, 16, 16, 14);

    private static final VoxelShape TOP =
            Block.box(0, 14, 0, 16, 16, 16);

    private static final VoxelShape SHAPE =
            Shapes.or(
                    NORTH,
                    SOUTH,
                    WEST,
                    EAST,
                    TOP
            );

    @Override
    protected BlockState updateBlockStateFromBlockEntity(
            BlockState currentState,
            BECrystalGrowth be
    ) {
        return currentState.setValue(WORKING, be.isWorking());
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder
    ) {
        super.createBlockStateDefinition(builder);
        builder.add(WORKING);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(
            BlockPos pos,
            BlockState state
    ) {
        return AE2.CRYSTAL_GROWTH_BE.get().create(pos, state);
    }

    @Override
    public InteractionResult onActivated(
            final Level level,
            final BlockPos pos,
            final Player p,
            final InteractionHand hand,
            final @Nullable ItemStack heldItem,
            final BlockHitResult hit
    ) {
        if (!InteractionUtil.isInAlternateUseMode(p)) {
            final BECrystalGrowth cg =
                    (BECrystalGrowth) level.getBlockEntity(pos);

            if (cg != null) {
                if (!level.isClientSide()) {
                    hit.getDirection();

                    MenuOpener.open(
                            CrystalGrowthMenu.CRYSTAL_GROWTH_SHT,
                            p,
                            MenuLocators.forBlockEntity(cg)
                    );
                }

                return InteractionResult.sidedSuccess(
                        level.isClientSide()
                );
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public void onNeighborChange(
            BlockState state,
            net.minecraft.world.level.LevelReader level,
            BlockPos pos,
            BlockPos neighbor
    ) {
        super.onNeighborChange(
                state,
                level,
                pos,
                neighbor
        );

        if (level instanceof Level actualLevel
                && !actualLevel.isClientSide()) {

            BECrystalGrowth cg =
                    (BECrystalGrowth) actualLevel.getBlockEntity(pos);

            if (cg != null) {
                cg.onNeighborChanged();
            }
        }
    }
    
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
    public boolean useShapeForLightOcclusion(
            BlockState state
    ) {
        return false;
    }

    @Override
    public boolean propagatesSkylightDown(
            BlockState state,
            BlockGetter level,
            BlockPos pos
    ) {
        return true;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void animateTick(
            BlockState state,
            Level level,
            BlockPos pos,
            RandomSource r
    ) {
        BECrystalGrowth blockEntity =
                (BECrystalGrowth) level.getBlockEntity(pos);

        if (blockEntity == null || !blockEntity.isWorking()) {
            return;
        }

        for (int bolts = 0; bolts < 3; bolts++) {
            double x =
                    pos.getX() + 0.5
                            + (r.nextDouble() - 0.5) * 0.12;

            double y =
                    pos.getY() + 0.62
                            + (r.nextDouble() - 0.5) * 0.12;

            double z =
                    pos.getZ() + 0.5
                            + (r.nextDouble() - 0.5) * 0.12;

           /* level.addParticle(
                    DragonsHoard.CRYSTAL_GROWTH_LIGHTNING.get(),
                    x,
                    y,
                    z,
                    0,
                    0,
                    0
            );*/
        }
    }
}