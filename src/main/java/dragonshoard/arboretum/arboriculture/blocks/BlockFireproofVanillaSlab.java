
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.arboretum.arboriculture.IWoodTyped;

public abstract class BlockFireproofVanillaSlab
        extends BlockForestrySlab<EnumVanillaWoodType> {

    public static List<BlockFireproofVanillaSlab> create(final boolean doubleSlab) {
        List<BlockFireproofVanillaSlab> blocks = new ArrayList<>();
        PropertyVanillaWoodType[] variants =
                PropertyVanillaWoodType.create("variant", VARIANTS_PER_BLOCK);

        for (int i = 0; i < variants.length; i++) {
            PropertyVanillaWoodType variant = variants[i];

            BlockFireproofVanillaSlab block =
                    new BlockFireproofVanillaSlab(i) {
                @Override
                public PropertyVanillaWoodType getVariant() {
                    return variant;
                }

                @Override
                public boolean isDouble() {
                    return doubleSlab;
                }
            };

            blocks.add(block);
        }

        return blocks;
    }

    private BlockFireproofVanillaSlab(int blockNumber) {
        this(blockNumber, null);
    }

    private BlockFireproofVanillaSlab(int blockNumber, EnumVanillaWoodType fixedWoodType) {
        super(true, blockNumber, fixedWoodType);
    }

    public static List<BlockFireproofVanillaSlab> createIndividual(boolean doubleSlab) {
        List<BlockFireproofVanillaSlab> blocks = new ArrayList<>();
        for (EnumVanillaWoodType woodType : EnumVanillaWoodType.VALUES) {
            blocks.add(new BlockFireproofVanillaSlab(0, woodType) {
                @Override public PropertyVanillaWoodType getVariant() { return null; }
                @Override public boolean isDouble() { return doubleSlab; }
            });
        }
        return blocks;
    }

    @Override
    public EnumVanillaWoodType getWoodType(int meta) {
        if (getFixedWoodType() != null) return getFixedWoodType();
        meta &= ~8; // Unset the top/bottom slab bit.

        int variantCount = getVariant().getAllowedValues().size();
        int variantMeta =
                (meta % variantCount) + getBlockNumber() * VARIANTS_PER_BLOCK;

        return EnumVanillaWoodType.byMetadata(variantMeta);
    }
}
