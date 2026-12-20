package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;

public abstract class BlockArbPlanks extends BlockForestryPlanks<EnumForestryWoodType> {

    public static List<BlockArbPlanks> create(boolean fireproof) {
        List<BlockArbPlanks> blocks = new ArrayList<>();
        PropertyForestryWoodType[] variants =
                PropertyForestryWoodType.create("variant", VARIANTS_PER_BLOCK);

        for (int i = 0; i < variants.length; i++) {
            PropertyForestryWoodType variant = variants[i];
            blocks.add(new BlockArbPlanks(fireproof, i) {
                @Override
                public PropertyForestryWoodType getVariant() {
                    return variant;
                }
            });
        }
        return blocks;
    }

    /** Creates one metadata-free block for every Forestry wood type. */
    public static List<BlockArbPlanks> createIndividual(boolean fireproof) {
        return createIndividual(fireproof, EnumForestryWoodType.VALUES);
    }

    public static List<BlockArbPlanks> createIndividual(
            boolean fireproof,
            EnumForestryWoodType[] woodTypes) {

        List<BlockArbPlanks> blocks = new ArrayList<>();

        for (EnumForestryWoodType woodType : woodTypes) {
            blocks.add(new BlockArbPlanks(fireproof, woodType) {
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

    private BlockArbPlanks(boolean fireproof, int blockNumber) {
        super(fireproof, blockNumber);
    }

    private BlockArbPlanks(boolean fireproof, EnumForestryWoodType woodType) {
        super(fireproof, woodType);
    }

    @Override
    public EnumForestryWoodType getWoodType(int meta) {
        if (hasFixedWoodType()) {
            return getFixedWoodType();
        }
        int variantMeta = (meta % getVariant().getAllowedValues().size())
                + getBlockNumber() * VARIANTS_PER_BLOCK;
        return EnumForestryWoodType.byMetadata(variantMeta);
    }
}
