
package dragonshoard.binnie.extratrees.blocks;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import dragonshoard.binnie.extratrees.blocks.property.PropertyETTypeFruit;
import dragonshoard.binnie.extratrees.genetics.ETTreeDefinition;
import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.registration.BlockRegistration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

public class BlockETDefaultLeavesFruit extends BlockAbstractLeaves {

    private static final int VARIANTS_PER_BLOCK = 4;

    /*
     * One shared property avoids accessing an uninitialized property field
     * while Block constructs its state definition.
     */
    private static final PropertyETTypeFruit VARIANT =
            PropertyETTypeFruit.create(
                    "variant",
                    0,
                    PropertyETTypeFruit.getDefinitions().size()
            );

    protected final int blockNumber;

    public BlockETDefaultLeavesFruit(int blockNumber) {
        super();
        this.blockNumber = blockNumber;

        registerDefaultState(defaultBlockState()
                .setValue(VARIANT, getTreeType(0))
                .setValue(CHECK_DECAY, false)
                .setValue(DECAYABLE, true));
    }

    public static List<BlockETDefaultLeavesFruit> create() {
        List<BlockETDefaultLeavesFruit> blocks = new ArrayList<>();

        int blockCount =
                PropertyETTypeFruit.getBlockCount(VARIANTS_PER_BLOCK);

        for (int blockNumber = 0; blockNumber < blockCount; blockNumber++) {
            blocks.add(new BlockETDefaultLeavesFruit(blockNumber));
        }

        return blocks;
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder
    ) {
        super.createBlockStateDefinition(builder);
        builder.add(VARIANT);
    }

    public int getBlockNumber() {
        return blockNumber;
    }

    @Nullable
    public PropertyETTypeFruit.LeafVariant getLeafVariant(
            BlockState state
    ) {
        if (!state.is(this)) {
            return null;
        }

        PropertyETTypeFruit.LeafVariant variant =
                state.getValue(VARIANT);

        int minMetadata = blockNumber * VARIANTS_PER_BLOCK;
        int maxMetadata = minMetadata + VARIANTS_PER_BLOCK - 1;

        if (variant.metadata < minMetadata
                || variant.metadata > maxMetadata) {
            return null;
        }

        return variant;
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            net.minecraft.world.phys.HitResult target,
            BlockGetter world,
            BlockPos pos,
            net.minecraft.world.entity.player.Player player
    ) {
        int metadata = damageDropped(state);

        ItemStack stack = new ItemStack(this);
        TileEntityMetadata.setItemDamage(stack, metadata);

        return stack;
    }

    private int damageDropped(BlockState state) {
        PropertyETTypeFruit.LeafVariant variant = getLeafVariant(state);

        if (variant == null) {
            return 0;
        }

        return variant.metadata - blockNumber * VARIANTS_PER_BLOCK;
    }

    public PropertyETTypeFruit.LeafVariant getTreeType(int meta) {
        int variantMeta =
                (meta % VARIANTS_PER_BLOCK)
                        + blockNumber * VARIANTS_PER_BLOCK;

        return PropertyETTypeFruit.getVariant(variantMeta);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        int meta = TileEntityMetadata.getItemDamage(
                context.getItemInHand()
        );

        return defaultBlockState()
                .setValue(VARIANT, getTreeType(meta));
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
        if (!player.getMainHandItem().isEmpty()
                || !player.getOffhandItem().isEmpty()) {
            return InteractionResult.PASS;
        }

        ITree tree = getTree(level, pos);

        if (tree == null) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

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

        level.setBlock(pos, ordinaryLeaves, 3);

        for (ItemStack fruit : products) {
            ItemStack remaining = fruit.copy();

            if (!player.getInventory().add(remaining)) {
                Block.popResource(level, pos, remaining);
            }
        }

        return InteractionResult.CONSUME;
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

        // Add saplings.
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

        // Add fruit when these leaves are currently fruit-bearing.
        ITreeGenome genome = tree.getGenome();
        IFruitProvider fruitProvider = genome.getFruitProvider();

        if (fruitProvider.isFruitLeaf(genome, level, pos)) {
            NonNullList<ItemStack> produceStacks = tree.produceStacks(
                    level,
                    pos,
                    Integer.MAX_VALUE
            );

            drops.addAll(produceStacks);
        }
    }

    @Override
    protected ITree getTree(BlockGetter world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);

        PropertyETTypeFruit.LeafVariant variant =
                getLeafVariant(state);

        if (variant == null) {
            return null;
        }

        return variant.definition.getIndividual();
    }

    @Override
    public int colorMultiplier(
            BlockState state,
            @Nullable net.minecraft.world.level.BlockAndTintGetter world,
            @Nullable BlockPos pos,
            int tintIndex
    ) {
        PropertyETTypeFruit.LeafVariant variant =
                getLeafVariant(state);

        ETTreeDefinition treeDefinition =
                variant != null
                        ? variant.definition
                        : ETTreeDefinition.OrchardApple;

        ITreeGenome genome = treeDefinition.getGenome();

        if (tintIndex == BlockAbstractLeaves.FRUIT_COLOR_INDEX) {
            IFruitProvider fruitProvider = genome.getFruitProvider();
            return fruitProvider.getDecorativeColor();
        }

        ILeafSpriteProvider spriteProvider =
                genome.getPrimary().getLeafSpriteProvider();

        return spriteProvider.getColor(false);
    }
}
