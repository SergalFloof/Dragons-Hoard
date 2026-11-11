
package dragonshoard.forestry.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

import com.mojang.authlib.GameProfile;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.items.ItemHandlerHelper;

import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;
import dragonshoard.forestry.core.network.packets.PacketFXSignal;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.registration.BlockRegistration;

/**
 * Genetic fruit leaves with no tile entity, used for worldgen trees.
 * Similar to default leaves, but these can produce and drop fruit.
 */
public abstract class BlockDefaultLeavesFruit extends BlockAbstractLeaves {

    private static final int VARIANTS_PER_BLOCK = 4;

    public static List<BlockDefaultLeavesFruit> create() {
        List<BlockDefaultLeavesFruit> blocks = new ArrayList<>();

        int blockCount =
                PropertyTreeTypeFruit.getBlockCount(VARIANTS_PER_BLOCK);

        for (int blockNumber = 0; blockNumber < blockCount; blockNumber++) {
            PropertyTreeTypeFruit variant =
                    PropertyTreeTypeFruit.create(
                            "variant",
                            blockNumber,
                            VARIANTS_PER_BLOCK
                    );

            BlockDefaultLeavesFruit block =
                    new BlockDefaultLeavesFruit(blockNumber) {
                        @Override
                        public PropertyTreeTypeFruit getVariant() {
                            return variant;
                        }
                    };

            blocks.add(block);
        }

        return blocks;
    }

    protected final int blockNumber;

    protected BlockDefaultLeavesFruit(int blockNumber) {
        this.blockNumber = blockNumber;

        PropertyTreeTypeFruit variant = getVariant();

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

    public abstract PropertyTreeTypeFruit getVariant();

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {

        super.createBlockStateDefinition(builder);
        builder.add(getVariant());
    }

    @Nullable
    public PropertyTreeTypeFruit.LeafVariant getLeafVariant(BlockState state) {
        if (state.is(this)) {
            return state.getValue(getVariant());
        }

        return null;
    }

    public PropertyTreeTypeFruit.LeafVariant getTreeType(int meta) {
        int variantCount = getVariant().getAllowedValues().size();
        int variantMeta =
                (meta % variantCount) + blockNumber * VARIANTS_PER_BLOCK;

        return PropertyTreeTypeFruit.getVariant(variantMeta);
    }

    @Override
    protected void getLeafDrop(
            NonNullList<ItemStack> drops,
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

        ITreeGenome genome = tree.getGenome();
        IFruitProvider fruitProvider = genome.getFruitProvider();

        if (fruitProvider.isFruitLeaf(genome, level, pos)) {
            drops.addAll(
                    tree.produceStacks(level, pos, Integer.MAX_VALUE)
            );
        }
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {

        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        if (!mainHand.isEmpty() || !offHand.isEmpty()) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        ITree tree = getTree(level, pos);

        if (tree == null) {
            return InteractionResult.PASS;
        }

        PacketFXSignal packet = new PacketFXSignal(
                PacketFXSignal.VisualFXType.BLOCK_BREAK,
                PacketFXSignal.SoundFXType.BLOCK_BREAK,
                pos,
                state
        );

        NetworkUtil.sendNetworkPacket(packet, pos, level);

        IFruitProvider fruitProvider =
                tree.getGenome().getFruitProvider();

        NonNullList<ItemStack> products = tree.produceStacks(
                level,
                pos,
                fruitProvider.getRipeningPeriod()
        );

        BlockState ordinaryLeaves =
                BlockRegistration.getDefaultLeaves(tree.getIdent());

        if (ordinaryLeaves == null) {
            return InteractionResult.PASS;
        }

        level.setBlock(pos, ordinaryLeaves, Block.UPDATE_ALL);

        for (ItemStack fruit : products) {
            ItemHandlerHelper.giveItemToPlayer(player, fruit);
        }

        return InteractionResult.CONSUME;
    }

    @Override
    @Nullable
    protected ITree getTree(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);

        PropertyTreeTypeFruit.LeafVariant variant =
                getLeafVariant(state);

        if (variant != null) {
            return variant.definition.getIndividual();
        }

        return null;
    }

    /* MODELS */

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        List<PropertyTreeTypeFruit.LeafVariant> variants =
                new ArrayList<>(getVariant().getAllowedValues());

        for (int meta = 0; meta < variants.size(); meta++) {
            manager.registerItemModel(
                    item,
                    meta,
                    "leaves.default.fruit." + blockNumber
            );
        }
    }

    /* COLOR */

    @Override
    @OnlyIn(Dist.CLIENT)
    public int colorMultiplier(
            BlockState state,
            @Nullable net.minecraft.world.level.BlockAndTintGetter level,
            @Nullable BlockPos pos,
            int tintIndex) {

        PropertyTreeTypeFruit.LeafVariant variant =
                getLeafVariant(state);

        TreeDefinition treeDefinition =
                variant != null ? variant.definition : TreeDefinition.Oak;

        ITreeGenome genome = treeDefinition.getGenome();

        if (tintIndex == BlockAbstractLeaves.FRUIT_COLOR_INDEX) {
            return genome.getFruitProvider().getDecorativeColor();
        }

        ILeafSpriteProvider spriteProvider =
                genome.getPrimary().getLeafSpriteProvider();

        return spriteProvider.getColor(false);
    }
}
