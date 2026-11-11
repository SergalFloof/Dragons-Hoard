
package dragonshoard.forestry.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.Item;
import dragonshoard.forestry.api.core.IModelManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.mojang.authlib.GameProfile;

import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;

/**
 * Genetic leaves with no tile entity, used for worldgen trees.
 * Similar to decorative leaves, but these drop saplings and can be used for pollination.
 */
public abstract class BlockDefaultLeaves extends BlockAbstractLeaves {
    private static final int VARIANTS_PER_BLOCK = 4;

    public static List<BlockDefaultLeaves> create() {
        List<BlockDefaultLeaves> blocks = new ArrayList<>();

        int blockCount = PropertyTreeType.getBlockCount(VARIANTS_PER_BLOCK);

        for (int blockNumber = 0; blockNumber < blockCount; blockNumber++) {
            final PropertyTreeType variant =
                    PropertyTreeType.create("variant", blockNumber, VARIANTS_PER_BLOCK);

            BlockDefaultLeaves block = new BlockDefaultLeaves(blockNumber) {
                @Override
                public PropertyTreeType getVariant() {
                    return variant;
                }
            };

            blocks.add(block);
        }

        return blocks;
    }

    protected final int blockNumber;

    protected BlockDefaultLeaves(int blockNumber) {
        this.blockNumber = blockNumber;

        PropertyTreeType variant = getVariant();

        registerDefaultState(
                stateDefinition.any()
                        .setValue(variant, variant.getFirstType())
                        .setValue(CHECK_DECAY, false)
                        .setValue(DECAYABLE, true)
        );
    }

    public int getBlockNumber() {
        return blockNumber;
    }

    public abstract PropertyTreeType getVariant();

    @Nullable
    public TreeDefinition getTreeDefinition(BlockState state) {
        if (state.is(this)) {
            return state.getValue(getVariant());
        }

        return null;
    }

    /**
     * Resolves the tree type represented by a local variant index.
     */
    public TreeDefinition getTreeType(int meta) {
        int variantCount = getVariant().getAllowedValues().size();
        int variantMeta = (meta % variantCount)
                + blockNumber * VARIANTS_PER_BLOCK;

        return TreeDefinition.byMetadata(variantMeta);
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(getVariant());
    }

    @Override
    protected void getLeafDrop(
            NonNullList<net.minecraft.world.item.ItemStack> drops,
            Level level,
            @Nullable GameProfile playerProfile,
            BlockPos pos,
            float saplingModifier,
            int fortune) {

        ITree tree = getTree(level, pos);

        if (tree == null) {
            return;
        }

        List<ITree> saplings =
                tree.getSaplings(level, playerProfile, pos, saplingModifier);

        for (ITree sapling : saplings) {
            if (sapling != null) {
                drops.add(
                        TreeManager.treeRoot.getMemberStack(
                                sapling,
                                EnumGermlingType.SAPLING
                        )
                );
            }
        }
    }

    @Override
    @Nullable
    protected ITree getTree(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        TreeDefinition treeDefinition = getTreeDefinition(state);

        if (treeDefinition != null) {
            return treeDefinition.getIndividual();
        }

        return null;
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(
            net.minecraftforge.api.distmarker.Dist.CLIENT)
    public int colorMultiplier(
            BlockState state,
            @Nullable net.minecraft.world.level.BlockAndTintGetter level,
            @Nullable BlockPos pos,
            int tintIndex) {

        TreeDefinition treeDefinition = getTreeDefinition(state);

        if (treeDefinition == null) {
            treeDefinition = TreeDefinition.Oak;
        }

        return treeDefinition.getGenome()
                .getPrimary()
                .getLeafSpriteProvider()
                .getColor(false);
    }
    
    /* MODELS */

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        for (BlockState state : stateDefinition.getPossibleStates()) {
        	int meta = getVariant().getAllowedValues()
        	        .stream()
        	        .filter(variant -> variant.equals(state.getValue(getVariant())))
        	        .findFirst()
        	        .map(tree -> new ArrayList<>(getVariant().getAllowedValues()).indexOf(tree))
        	        .orElse(0);

            manager.registerItemModel(
                    item,
                    meta,
                    "leaves.default." + blockNumber);
        }
    }
}
