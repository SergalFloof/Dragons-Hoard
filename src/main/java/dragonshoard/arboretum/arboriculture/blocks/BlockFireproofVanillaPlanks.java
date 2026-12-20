package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.EnumVanillaWoodType;

public abstract class BlockFireproofVanillaPlanks extends BlockForestryPlanks<EnumVanillaWoodType> {

    public static List<BlockFireproofVanillaPlanks> create() {
        List<BlockFireproofVanillaPlanks> blocks = new ArrayList<>();
        PropertyVanillaWoodType[] variants =
                PropertyVanillaWoodType.create("variant", VARIANTS_PER_BLOCK);

        for (int i = 0; i < variants.length; i++) {
            PropertyVanillaWoodType variant = variants[i];
            blocks.add(new BlockFireproofVanillaPlanks(i) {
                @Override
                public PropertyVanillaWoodType getVariant() {
                    return variant;
                }
            });
        }
        return blocks;
    }

    /** Creates one metadata-free fireproof plank block for each vanilla wood type. */
    public static List<BlockFireproofVanillaPlanks> createIndividual() {
        List<BlockFireproofVanillaPlanks> blocks = new ArrayList<>();
        for (EnumVanillaWoodType woodType : EnumVanillaWoodType.VALUES) {
            blocks.add(new BlockFireproofVanillaPlanks(woodType) {
                @Override
                public PropertyVanillaWoodType getVariant() {
                    return null;
                }

                @Override
                public EnumVanillaWoodType getWoodType(int meta) {
                    return getFixedWoodType();
                }
            });
        }
        return blocks;
    }

    private BlockFireproofVanillaPlanks(int blockNumber) {
        super(true, blockNumber);
    }

    private BlockFireproofVanillaPlanks(EnumVanillaWoodType woodType) {
        super(true, woodType);
    }

    @Override
    public EnumVanillaWoodType getWoodType(int meta) {
        if (hasFixedWoodType()) {
            return getFixedWoodType();
        }
        int variantMeta = (meta % getVariant().getAllowedValues().size())
                + getBlockNumber() * VARIANTS_PER_BLOCK;
        return EnumVanillaWoodType.byMetadata(variantMeta);
    }
}
