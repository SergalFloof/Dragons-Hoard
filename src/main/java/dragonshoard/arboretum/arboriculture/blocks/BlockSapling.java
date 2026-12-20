
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import dragonshoard.arboretum.api.arboriculture.EnumGermlingType;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;
import dragonshoard.arboretum.arboriculture.tiles.TileSapling;
import dragonshoard.arboretum.core.models.IItemModelProvider;
import dragonshoard.arboretum.core.models.ModelManager;
import dragonshoard.core.client.render.IColoredBlock;
import dragonshoard.core.util.CoreItemStackUtil;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class BlockSapling extends BlockTreeContainer
implements EntityBlock, BonemealableBlock, IItemModelProvider, IColoredBlock {

    protected static final VoxelShape SAPLING_SHAPE =
            Block.box(1.6D, 0.0D, 1.6D, 14.4D, 12.8D, 14.4D);

    public static final PropertyTree TREE = new PropertyTree("tree");

    private final Supplier<BlockEntityType<TileSapling>> tileType;

    public BlockSapling(
            Supplier<BlockEntityType<TileSapling>> tileType) {

        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .instabreak()
                .sound(SoundType.GRASS));

        this.tileType = tileType;

        registerDefaultState(defaultBlockState().setValue(
                TREE,
                TreeDefinition.Oak.getSpecies()
        ));
    }

    /* BLOCK ENTITY */

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileSapling(tileType.get(), pos, state);
    }

    /* SHAPES AND RENDERING */

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return SAPLING_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    
    @Override
    public int colorMultiplier(
            BlockState state,
            @Nullable BlockAndTintGetter level,
            @Nullable BlockPos pos,
            int tintIndex
    ) {
        if (level == null || pos == null) {
            return 0xFFFFFF;
        }

        TileSapling sapling = CoreBlockEntityUtil.getTile(
                level,
                pos,
                TileSapling.class
        );

        if (sapling == null || sapling.getTree() == null) {
            return 0xFFFFFF;
        }

        // The block model uses tint 0 for leaves and tint 1 for wood.
        // The item model uses the opposite layer order.
        int germlingTintIndex = switch (tintIndex) {
            case 0 -> 1;
            case 1 -> 0;
            default -> -1;
        };

        if (germlingTintIndex < 0) {
            return 0xFFFFFF;
        }

        return sapling.getTree()
                .getGenome()
                .getPrimary()
                .getGermlingColour(
                        EnumGermlingType.SAPLING,
                        germlingTintIndex
                );
    }

    /* STATES */

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(TREE);
    }

    /* MODELS */

    @Override
    public void registerModel(Item item, ModelManager manager) {
        manager.registerItemModel(item, 0, "germlings/sapling.tree_larch");
    }

    /* PLANTING */

    public static boolean canBlockStay(BlockGetter level, BlockPos pos) {
        TileSapling tile = CoreBlockEntityUtil.getTile(level, pos, TileSapling.class);

        if (tile == null) {
            return false;
        }

        ITree tree = tile.getTree();
        return tree != null && tree.canStay(level, pos);
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            net.minecraft.world.level.block.Block block,
            BlockPos fromPos,
            boolean isMoving) {

        super.neighborChanged(state, level, pos, block, fromPos, isMoving);

        if (!level.isClientSide && !canBlockStay(level, pos)) {
            dropAsSapling(level, pos);
            level.removeBlock(pos, false);
        }
    }

    /* REMOVING */

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
        return List.of();
    }

    @Override
    public void playerWillDestroy(
            Level level,
            BlockPos pos,
            BlockState state,
            Player player) {

        if (!level.isClientSide && !player.isCreative()) {
            dropAsSapling(level, pos);
        }

        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            net.minecraft.world.phys.HitResult target,
            BlockGetter level,
            BlockPos pos,
            Player player) {

        TileSapling sapling = CoreBlockEntityUtil.getTile(level, pos, TileSapling.class);

        if (sapling == null || sapling.getTree() == null) {
            return ItemStack.EMPTY;
        }

        return TreeManager.treeRoot.getMemberStack(
                sapling.getTree(),
                EnumGermlingType.SAPLING
        );
    }

    private static void dropAsSapling(Level level, BlockPos pos) {
        if (level.isClientSide) {
            return;
        }

        ItemStack drop = getDrop(level, pos);

        if (!drop.isEmpty()) {
            CoreItemStackUtil.dropItemStackAsEntity(drop, level, pos);
        }
    }

    private static ItemStack getDrop(BlockGetter level, BlockPos pos) {
        TileSapling sapling = CoreBlockEntityUtil.getTile(level, pos, TileSapling.class);

        if (sapling != null) {
            ITree tree = sapling.getTree();

            if (tree != null) {
                return TreeManager.treeRoot.getMemberStack(
                        tree,
                        EnumGermlingType.SAPLING
                );
            }
        }

        return ItemStack.EMPTY;
    }

    /* BONEMEAL */

    @Override
    public boolean isValidBonemealTarget(
            LevelReader level,
            BlockPos pos,
            BlockState state,
            boolean isClient) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(
            Level level,
            RandomSource random,
            BlockPos pos,
            BlockState state) {

        TileSapling sapling = CoreBlockEntityUtil.getTile(level, pos, TileSapling.class);

        return sapling != null
                && sapling.canAcceptBoneMeal(new Random(random.nextLong()));
    }

    @Override
    public void performBonemeal(
            ServerLevel level,
            RandomSource random,
            BlockPos pos,
            BlockState state) {

        TileSapling sapling = CoreBlockEntityUtil.getTile(level, pos, TileSapling.class);

        if (sapling != null) {
            sapling.tryGrow(new Random(random.nextLong()), true);
        }
    }
}
