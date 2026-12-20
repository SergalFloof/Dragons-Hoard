
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.IFruitProvider;
import dragonshoard.arboretum.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.api.core.IItemModelRegister;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;
import dragonshoard.arboretum.core.models.IItemModelProvider;
import dragonshoard.arboretum.core.models.ModelManager;
import dragonshoard.core.client.render.IColoredBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.StateDefinition;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.IForgeShearable;

public abstract class BlockDecorativeLeaves extends Block
implements IItemModelProvider, IColoredBlock, IForgeShearable {

    private static final int VARIANTS_PER_BLOCK = 16;

    public static List<BlockDecorativeLeaves> create() {
        List<BlockDecorativeLeaves> blocks = new ArrayList<>();

        int blockCount = PropertyTreeType.getBlockCount(VARIANTS_PER_BLOCK);

        for (int blockNumber = 0; blockNumber < blockCount; blockNumber++) {
            PropertyTreeType variant =
                    PropertyTreeType.create("variant", blockNumber, VARIANTS_PER_BLOCK);

            BlockDecorativeLeaves block = new BlockDecorativeLeaves(blockNumber) {
                @Override
                public PropertyTreeType getVariant() {
                    return variant;
                }
            };

            blocks.add(block);
        }

        return blocks;
    }

    private final int blockNumber;

    protected BlockDecorativeLeaves(int blockNumber) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .strength(0.2F)
                .sound(SoundType.GRASS)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .noOcclusion());

        this.blockNumber = blockNumber;

        registerDefaultState(defaultBlockState()
                .setValue(getVariant(), getVariant().getFirstType()));
    }

    public int getBlockNumber() {
        return blockNumber;
    }

    public abstract PropertyTreeType getVariant();

    public TreeDefinition getTreeType(int meta) {
        int variantCount = getVariant().getAllowedValues().size();
        int variantMeta = (meta % variantCount)
                + blockNumber * VARIANTS_PER_BLOCK;

        return TreeDefinition.byMetadata(variantMeta);
    }

    public int getMetadata(TreeDefinition treeDefinition) {
        return treeDefinition.getMetadata()
                - blockNumber * VARIANTS_PER_BLOCK;
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(getVariant());
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {

        TreeDefinition treeDefinition = state.getValue(getVariant());

        if (TreeDefinition.Willow.equals(treeDefinition)) {
            return Shapes.empty();
        }

        return super.getCollisionShape(state, level, pos, context);
    }

    @Override
    public void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity) {

        entity.setDeltaMovement(
                entity.getDeltaMovement().multiply(0.4D, 1.0D, 0.4D));
    }

    /* MODELS */

    @Override
    public void registerModel(Item item, ModelManager manager) {
        manager.registerItemModel(
                item,
                0,
                "leaves.decorative." + blockNumber
        );
    }

    /* FIRE PROPERTIES */

    @Override
    public int getFlammability(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return 60;
    }

    @Override
    public int getFireSpreadSpeed(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {

        if (direction == Direction.DOWN) {
            return 20;
        } else if (direction != Direction.UP) {
            return 10;
        }

        return 5;
    }

    /* SHEARING */

    @Override
    public boolean isShearable(
            ItemStack item,
            Level level,
            BlockPos pos) {
        return true;
    }

    @Override
    public List<ItemStack> onSheared(
            @Nullable Player player,
            ItemStack item,
            Level level,
            BlockPos pos,
            int fortune) {

        BlockState state = level.getBlockState(pos);
        TreeDefinition treeDefinition = state.getValue(getVariant());

        ItemStack leaves = new ItemStack(this);

        CompoundTag blockStateTag =
                leaves.getOrCreateTagElement("BlockStateTag");

        blockStateTag.putString(
                getVariant().getName(),
                getVariant().getName(treeDefinition));

        return List.of(leaves);
    }

    /* COLOR */

    @Override
    @OnlyIn(Dist.CLIENT)
    public int colorMultiplier(
            BlockState state,
            @Nullable net.minecraft.world.level.BlockAndTintGetter world,
            @Nullable BlockPos pos,
            int tintIndex) {

        TreeDefinition treeDefinition = state.getValue(getVariant());
        ITreeGenome genome = treeDefinition.getGenome();

        if (tintIndex == BlockAbstractLeaves.FRUIT_COLOR_INDEX) {
            IFruitProvider fruitProvider = genome.getFruitProvider();
            return fruitProvider.getDecorativeColor();
        }

        ILeafSpriteProvider spriteProvider =
                genome.getPrimary().getLeafSpriteProvider();

        return spriteProvider.getColor(false);
    }
    
    @Override
    public int getLightBlock(
            BlockState state,
            BlockGetter level,
            BlockPos pos) {
        return 1;
    }
}
