
package dragonshoard.binnie.extratrees.blocks;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import dragonshoard.binnie.extratrees.genetics.ETTreeDefinition;
import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class BlockETDefaultLeaves extends BlockAbstractLeaves {

    private static final int VARIANTS_PER_BLOCK = 4;

    /*
     * Shared property containing all Extra Trees species.
     * ETTreeDefinition must implement Minecraft's StringRepresentable
     * for this property to be created.
     */
    public static final EnumProperty<ETTreeDefinition> VARIANT =
            EnumProperty.create("variant", ETTreeDefinition.class);

    private final int blockNumber;

    public BlockETDefaultLeaves(int blockNumber) {
        super();
        this.blockNumber = blockNumber;

        registerDefaultState(defaultBlockState()
                .setValue(VARIANT, getTreeType(0))
                .setValue(CHECK_DECAY, false)
                .setValue(DECAYABLE, true));
    }

    public static List<BlockETDefaultLeaves> create() {
        List<BlockETDefaultLeaves> blocks = new ArrayList<>();

        int blockCount = (int) Math.ceil(
                (double) ETTreeDefinition.VALUES.length / VARIANTS_PER_BLOCK
        );

        for (int blockNumber = 0; blockNumber < blockCount; blockNumber++) {
            blocks.add(new BlockETDefaultLeaves(blockNumber));
        }

        return blocks;
    }

    public int getBlockNumber() {
        return blockNumber;
    }

    @Nullable
    public ETTreeDefinition getTreeDefinition(BlockState state) {
        if (!state.is(this)) {
            return null;
        }

        return state.getValue(VARIANT);
    }

    private int damageDropped(BlockState state) {
        ETTreeDefinition treeDefinition = getTreeDefinition(state);

        if (treeDefinition == null) {
            return 0;
        }

        return treeDefinition.getMetadata() - blockNumber * VARIANTS_PER_BLOCK;
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder
    ) {
        super.createBlockStateDefinition(builder);
        builder.add(VARIANT);
    }

    public ETTreeDefinition getTreeType(int meta) {
        int variantMeta =
                (meta % VARIANTS_PER_BLOCK)
                        + blockNumber * VARIANTS_PER_BLOCK;

        return ETTreeDefinition.byMetadata(variantMeta);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        int meta = TileEntityMetadata.getItemDamage(
                context.getItemInHand()
        );

        return defaultBlockState().setValue(VARIANT, getTreeType(meta));
    }

    @Override
    protected void getLeafDrop(
            NonNullList<ItemStack> drops,
            Level level,
            @Nullable GameProfile playerProfile,
            BlockPos pos,
            float saplingModifier,
            int fortune
    ) {
        ITree tree = getTree(level, pos);

        if (tree == null) {
            return;
        }

        List<ITree> saplings = tree.getSaplings(
                level,
                playerProfile,
                pos,
                saplingModifier
        );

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
    protected ITree getTree(BlockGetter world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        ETTreeDefinition treeDefinition = getTreeDefinition(state);

        return treeDefinition == null
                ? null
                : treeDefinition.getIndividual();
    }

    @Override
    public int colorMultiplier(
            BlockState state,
            @Nullable net.minecraft.world.level.BlockAndTintGetter world,
            @Nullable BlockPos pos,
            int tintIndex
    ) {
        ETTreeDefinition treeDefinition = getTreeDefinition(state);

        if (treeDefinition == null) {
            treeDefinition = ETTreeDefinition.OrchardApple;
        }

        ITreeGenome genome = treeDefinition.getGenome();

        return genome.getPrimary()
                .getLeafSpriteProvider()
                .getColor(false);
    }
}
