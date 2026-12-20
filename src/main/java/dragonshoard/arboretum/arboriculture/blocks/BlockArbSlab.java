
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;

public abstract class BlockArbSlab
        extends BlockForestrySlab<EnumForestryWoodType> {

    public static List<BlockArbSlab> create(
            boolean fireproof,
            boolean doubleSlab) {

        List<BlockArbSlab> blocks = new ArrayList<>();

        PropertyForestryWoodType[] variants =
            PropertyForestryWoodType.create("variant", VARIANTS_PER_BLOCK);

        for (int i = 0; i < variants.length; i++) {
            PropertyForestryWoodType variant = variants[i];

            BlockArbSlab block = new BlockArbSlab(fireproof, i) {
                @Override
                public PropertyForestryWoodType getVariant() {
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

    private BlockArbSlab(boolean fireproof, int blockNumber) {
        this(fireproof, blockNumber, null);
    }

    private BlockArbSlab(boolean fireproof, int blockNumber, EnumForestryWoodType fixedWoodType) {
        super(fireproof, blockNumber, fixedWoodType);
    }

    public static List<BlockArbSlab> createIndividual(
            boolean fireproof,
            boolean doubleSlab) {

        return createIndividual(
                fireproof,
                doubleSlab,
                EnumForestryWoodType.VALUES
        );
    }

    public static List<BlockArbSlab> createIndividual(
            boolean fireproof,
            boolean doubleSlab,
            EnumForestryWoodType[] woodTypes) {

        List<BlockArbSlab> blocks = new ArrayList<>();

        for (EnumForestryWoodType woodType : woodTypes) {
            blocks.add(new BlockArbSlab(fireproof, 0, woodType) {
                @Override
                public PropertyForestryWoodType getVariant() {
                    return null;
                }

                @Override
                public boolean isDouble() {
                    return doubleSlab;
                }
            });
        }

        return blocks;
    }
    @Override
    public EnumForestryWoodType getWoodType(int meta) {
        if (getFixedWoodType() != null) return getFixedWoodType();
        // Ignore the legacy top/bottom slab bit.
        meta &= ~8;

        int variantCount = getVariant().getAllowedValues().size();
        int variantMeta = (meta % variantCount)
            + getBlockNumber() * VARIANTS_PER_BLOCK;

        return EnumForestryWoodType.byMetadata(variantMeta);
    }
}
