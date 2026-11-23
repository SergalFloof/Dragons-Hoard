
package dragonshoard.binnie.extratrees.blocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.binnie.extratrees.blocks.property.PropertyETType;
import dragonshoard.binnie.extratrees.genetics.ETTreeDefinition;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.core.blocks.IColoredBlock;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.proxy.Proxies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.BlockAndTintGetter;

import net.minecraftforge.common.IForgeShearable;

public abstract class BlockETDecorativeLeaves extends Block
        implements IColoredBlock, IForgeShearable {

    private static final int VARIANTS_PER_BLOCK = 16;

    private final int blockNumber;

    public BlockETDecorativeLeaves(int blockNumber) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .strength(0.2F)
                .sound(SoundType.GRASS)
                .isSuffocating((state, level, pos) ->
                        !Proxies.common.fancyGraphicsEnabled())
                .isViewBlocking((state, level, pos) ->
                        !Proxies.common.fancyGraphicsEnabled()));

        this.blockNumber = blockNumber;
    }

    public static List<BlockETDecorativeLeaves> create() {
        List<BlockETDecorativeLeaves> blocks = new ArrayList<>();

        int blockCount = PropertyETType.getBlockCount(VARIANTS_PER_BLOCK);

        for (int blockNumber = 0; blockNumber < blockCount; blockNumber++) {
            final PropertyETType variant = PropertyETType.create(
                    "variant",
                    blockNumber,
                    VARIANTS_PER_BLOCK
            );

            BlockETDecorativeLeaves block =
                    new BlockETDecorativeLeaves(blockNumber) {
                        @Override
                        public PropertyETType getVariant() {
                            return variant;
                        }
                    };

            blocks.add(block);
        }

        return blocks;
    }

    public int getBlockNumber() {
        return blockNumber;
    }

    public abstract PropertyETType getVariant();

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder
    ) {
        builder.add(getVariant());
    }

    public ETTreeDefinition getTreeType(int meta) {
        int variantCount = getVariant().getAllowedValues().size();
        int variantMeta =
                (meta % variantCount) + blockNumber * VARIANTS_PER_BLOCK;

        return ETTreeDefinition.byMetadata(variantMeta);
    }

    public int getMetaFromState(BlockState state) {
        return damageDropped(state);
    }

    private int damageDropped(BlockState state) {
        return state.getValue(VARIANT).getMetadata()
                - blockNumber * VARIANTS_PER_BLOCK;
    }

    @Override
    public BlockState getStateForPlacement(
            net.minecraft.world.item.context.BlockPlaceContext context
    ) {
        int meta = TileEntityMetadata.getItemDamage(
                context.getItemInHand()
        );

        ETTreeDefinition type = getTreeType(meta);

        return defaultBlockState().setValue(getVariant(), type);
    }

    @Override
    public void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity
    ) {
        entity.setDeltaMovement(
                entity.getDeltaMovement().multiply(0.4D, 1.0D, 0.4D)
        );
    }

    @Override
    public boolean skipRendering(
            BlockState state,
            BlockState adjacentState,
            Direction direction
    ) {
        if (Proxies.common.fancyGraphicsEnabled()
                || !adjacentState.is(this)) {
            return super.skipRendering(state, adjacentState, direction);
        }

        return true;
    }

    @Override
    public int getLightBlock(
            BlockState state,
            BlockGetter world,
            BlockPos pos
    ) {
        return 1;
    }

    @Override
    public int getFlammability(
            BlockState state,
            BlockGetter world,
            BlockPos pos,
            Direction direction
    ) {
        return 60;
    }

    @Override
    public int getFireSpreadSpeed(
            BlockState state,
            BlockGetter world,
            BlockPos pos,
            Direction direction
    ) {
        if (direction == Direction.DOWN) {
            return 20;
        } else if (direction != Direction.UP) {
            return 10;
        }

        return 5;
    }

    @Override
    public boolean isShearable(
            ItemStack item,
            Level world,
            BlockPos pos
    ) {
        return true;
    }

    @Override
    public List<ItemStack> onSheared(
            @Nullable Player player,
            ItemStack item,
            Level world,
            BlockPos pos,
            int fortune
    ) {
        BlockState state = world.getBlockState(pos);

        ItemStack leaves = TileEntityMetadata.getItemStack(
                this,
                damageDropped(state)
        );

        return Collections.singletonList(leaves);
    }

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            net.minecraft.world.level.storage.loot.LootParams.Builder builder
    ) {
        // Decorative leaves do not produce ordinary drops.
        return Collections.emptyList();
    }

    @Override
    public int colorMultiplier(
            BlockState state,
            @Nullable BlockAndTintGetter world,
            @Nullable BlockPos pos,
            int tintIndex
    ) {
        ETTreeDefinition treeDefinition = state.getValue(getVariant());
        ITreeGenome genome = treeDefinition.getGenome();

        if (tintIndex == 0) {
            return genome.getPrimary()
                    .getLeafSpriteProvider()
                    .getColor(false);
        }

        IFruitProvider fruitProvider = genome.getFruitProvider();
        return fruitProvider.getDecorativeColor();
    }
}
