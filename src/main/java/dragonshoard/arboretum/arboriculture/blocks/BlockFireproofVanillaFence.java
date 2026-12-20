
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.EnumVanillaWoodType;

public abstract class BlockFireproofVanillaFence extends BlockForestryFence<EnumVanillaWoodType> {

    public static List<BlockFireproofVanillaFence> create() {
        List<BlockFireproofVanillaFence> blocks = new ArrayList<>();

        PropertyVanillaWoodType[] variants =
                PropertyVanillaWoodType.create("variant", VARIANTS_PER_BLOCK);

        for (int i = 0; i < variants.length; i++) {
            PropertyVanillaWoodType variant = variants[i];

            BlockFireproofVanillaFence block = new BlockFireproofVanillaFence(i) {
                @Override
                public PropertyVanillaWoodType getVariant() {
                    return variant;
                }
            };

            blocks.add(block);
        }

        return blocks;
    }

    private BlockFireproofVanillaFence(int blockNumber) {
        this(blockNumber, null);
    }

    private BlockFireproofVanillaFence(int blockNumber, EnumVanillaWoodType fixedWoodType) {
        super(true, blockNumber, fixedWoodType);
    }

    public static List<BlockFireproofVanillaFence> createIndividual() {
        List<BlockFireproofVanillaFence> blocks = new ArrayList<>();
        for (EnumVanillaWoodType woodType : EnumVanillaWoodType.VALUES) {
            blocks.add(new BlockFireproofVanillaFence(0, woodType) {
                @Override public PropertyVanillaWoodType getVariant() { return null; }
            });
        }
        return blocks;
    }

    @Override
    public EnumVanillaWoodType getWoodType(int meta) {
        if (getFixedWoodType() != null) return getFixedWoodType();
        int variantCount = getVariant().getAllowedValues().size();
        int variantMeta = (meta % variantCount)
                + getBlockNumber() * VARIANTS_PER_BLOCK;

        return EnumVanillaWoodType.byMetadata(variantMeta);
    }
}
