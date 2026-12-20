package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;

public abstract class BlockArbLog extends BlockForestryLog<EnumForestryWoodType> {

    public static List<BlockArbLog> create(boolean fireproof) {
        List<BlockArbLog> blocks = new ArrayList<>();
        PropertyForestryWoodType[] variants =
                PropertyForestryWoodType.create("variant", VARIANTS_PER_BLOCK);

        for (int i = 0; i < variants.length; i++) {
            PropertyForestryWoodType variant = variants[i];
            blocks.add(new BlockArbLog(fireproof, i) {
                @Override
                public PropertyForestryWoodType getVariant() {
                    return variant;
                }
            });
        }
        return blocks;
    }

    /** Creates one metadata-free block for every Forestry wood type. */
    public static List<BlockArbLog> createIndividual(boolean fireproof) {
        List<BlockArbLog> blocks = new ArrayList<>();
        for (EnumForestryWoodType woodType : EnumForestryWoodType.VALUES) {
            if (woodType == EnumForestryWoodType.SHRUB_LOG) {
                continue;
            }

            blocks.add(new BlockArbLog(fireproof, woodType) {
                @Override
                public PropertyForestryWoodType getVariant() {
                    return null;
                }

                @Override
                public EnumForestryWoodType getWoodType(int meta) {
                    return getFixedWoodType();
                }
            });
        
        }
        return blocks;
    }

    private BlockArbLog(boolean fireproof, int blockNumber) {
        super(fireproof, blockNumber);
    }

    private BlockArbLog(boolean fireproof, EnumForestryWoodType woodType) {
        super(fireproof, woodType);
    }

    @Override
    public EnumForestryWoodType getWoodType(int meta) {
        if (hasFixedWoodType()) {
            return getFixedWoodType();
        }
        int variantCount = getVariant().getAllowedValues().size();
        int firstMetadata = getVariant().getFirstType().getMetadata();
        return EnumForestryWoodType.byMetadata(firstMetadata + (meta % variantCount));
    }
}
