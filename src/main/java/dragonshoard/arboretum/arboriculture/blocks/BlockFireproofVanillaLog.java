package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.EnumVanillaWoodType;

public abstract class BlockFireproofVanillaLog extends BlockForestryLog<EnumVanillaWoodType> {

    public static List<BlockFireproofVanillaLog> create() {
        List<BlockFireproofVanillaLog> blocks = new ArrayList<>();
        PropertyVanillaWoodType[] variants =
                PropertyVanillaWoodType.create("variant", VARIANTS_PER_BLOCK);

        for (int i = 0; i < variants.length; i++) {
            PropertyVanillaWoodType variant = variants[i];
            blocks.add(new BlockFireproofVanillaLog(i) {
                @Override
                public PropertyVanillaWoodType getVariant() {
                    return variant;
                }
            });
        }
        return blocks;
    }

    /** Creates one metadata-free fireproof log block for each vanilla wood type. */
    public static List<BlockFireproofVanillaLog> createIndividual() {
        List<BlockFireproofVanillaLog> blocks = new ArrayList<>();
        for (EnumVanillaWoodType woodType : EnumVanillaWoodType.VALUES) {
            blocks.add(new BlockFireproofVanillaLog(woodType) {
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

    private BlockFireproofVanillaLog(int blockNumber) {
        super(true, blockNumber);
    }

    private BlockFireproofVanillaLog(EnumVanillaWoodType woodType) {
        super(true, woodType);
    }

    @Override
    public EnumVanillaWoodType getWoodType(int meta) {
        if (hasFixedWoodType()) {
            return getFixedWoodType();
        }
        int variantCount = getVariant().getAllowedValues().size();
        int variantMeta = (meta % variantCount) + getBlockNumber() * VARIANTS_PER_BLOCK;
        return EnumVanillaWoodType.byMetadata(variantMeta);
    }
}
