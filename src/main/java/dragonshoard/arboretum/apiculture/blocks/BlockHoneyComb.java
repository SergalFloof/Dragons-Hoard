
package dragonshoard.arboretum.apiculture.blocks;

import java.util.function.Predicate;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.apiculture.items.EnumHoneyComb;
import dragonshoard.arboretum.core.blocks.IBlockWithMeta;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.core.client.render.IColoredBlock;

public abstract class BlockHoneyComb extends Block
        implements IBlockWithMeta, IColoredBlock {

    public final int minMeta;

    public static BlockHoneyComb[] create() {
        BlockHoneyComb[] blocks = new BlockHoneyComb[2];

        for (int i = 0; i < blocks.length; i++) {
            HoneyCombPredicate filter = new HoneyCombPredicate(i, 16);

            // The second block only has one honeycomb variant.
            // Minecraft does not allow EnumProperties with one possible value,
            // so use the complete enum for that block.
            EnumProperty<EnumHoneyComb> variant =
                    i == 1
                            ? EnumProperty.create("type", EnumHoneyComb.class)
                            : EnumProperty.create(
                                    "type",
                                    EnumHoneyComb.class,
                                    filter::test
                            );

            blocks[i] = new BlockHoneyComb(filter.minMeta) {
                @Override
                protected EnumProperty<EnumHoneyComb> getVariant() {
                    return variant;
                }
            };
        }

        return blocks;
    }

    public BlockHoneyComb(int minMeta) {
        super(BlockBehaviour.Properties.of()
                .mapColor(net.minecraft.world.level.material.MapColor.WOOL)
                .strength(1.0F)
                .sound(SoundType.WOOL));

        this.minMeta = minMeta;

        registerDefaultState(
                defaultBlockState().setValue(
                        getVariant(),
                        getVariant().getPossibleValues().iterator().next()
                )
        );
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder
    ) {
        builder.add(getVariant());
    }

    protected abstract EnumProperty<EnumHoneyComb> getVariant();

    /**
     * Returns the item stack for a particular honeycomb variant.
     *
     * BlockStateTag is read by Minecraft's BlockItem when placing the block.
     */
    public ItemStack get(EnumHoneyComb honeyComb) {
        ItemStack stack = new ItemStack(this);

        stack.setDamageValue(honeyComb.ordinal() - this.minMeta);

        CompoundTag blockStateTag = new CompoundTag();
        blockStateTag.putString("type", honeyComb.getSerializedName());

        stack.getOrCreateTag().put("BlockStateTag", blockStateTag);

        return stack;
    }

    @Override
    public String getNameFromMeta(int meta) {
        return EnumHoneyComb.get(this.minMeta + meta).name;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int colorMultiplier(
            BlockState state,
            @Nullable BlockAndTintGetter level,
            @Nullable BlockPos pos,
            int tintIndex
    ) {
        EnumHoneyComb honeyComb = state.getValue(getVariant());

        if (tintIndex == 1) {
            return honeyComb.primaryColor;
        }

        return honeyComb.secondaryColor;
    }

    /**
     * Returns the tint for an inventory stack using its BlockStateTag variant.
     */
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        CompoundTag blockStateTag = stack.getTagElement("BlockStateTag");
        EnumHoneyComb honeyComb = null;

        if (blockStateTag != null) {
            String variantName = blockStateTag.getString("type");
            for (EnumHoneyComb variant : EnumHoneyComb.VALUES) {
                if (variant.getSerializedName().equals(variantName)) {
                    honeyComb = variant;
                    break;
                }
            }
        }

        if (honeyComb == null) {
            honeyComb = EnumHoneyComb.get(this.minMeta + stack.getDamageValue());
        }

        return tintIndex == 1
                ? honeyComb.primaryColor
                : honeyComb.secondaryColor;
    }

    /**
     * Retains the old secret-comb filtering rule for creative-tab registration.
     */
    public boolean isVisibleInCreativeTab(EnumHoneyComb honeyComb) {
        return !honeyComb.isSecret() || Config.isDebug;
    }

    private static class HoneyCombPredicate
            implements Predicate<EnumHoneyComb> {

        private final int minMeta;
        private final int maxMeta;

        private HoneyCombPredicate(int blockNumber, int variantsPerBlock) {
            this.minMeta = blockNumber * variantsPerBlock;
            this.maxMeta = this.minMeta + variantsPerBlock - 1;
        }

        @Override
        public boolean test(@Nullable EnumHoneyComb honeyComb) {
            return honeyComb != null
                    && honeyComb.ordinal() >= this.minMeta
                    && honeyComb.ordinal() <= this.maxMeta;
        }
    }
}
