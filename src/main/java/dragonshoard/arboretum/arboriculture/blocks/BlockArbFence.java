
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;
import dragonshoard.arboretum.arboriculture.IWoodTyped;

public abstract class BlockArbFence
        extends BlockForestryFence<EnumForestryWoodType>
        implements IWoodTyped {

    public static List<BlockArbFence> create(boolean fireproof) {
        List<BlockArbFence> blocks = new ArrayList<>();

        PropertyForestryWoodType[] variants =
                PropertyForestryWoodType.create("variant", VARIANTS_PER_BLOCK);

        for (int i = 0; i < variants.length; i++) {
            PropertyForestryWoodType variant = variants[i];

            BlockArbFence block = new BlockArbFence(fireproof, i) {
                @Override
                public PropertyForestryWoodType getVariant() {
                    return variant;
                }
            };

            blocks.add(block);
        }

        return blocks;
    }

    private BlockArbFence(boolean fireproof, int blockNumber) {
        this(fireproof, blockNumber, null);
    }

    private BlockArbFence(boolean fireproof, int blockNumber, EnumForestryWoodType fixedWoodType) {
        super(fireproof, blockNumber, fixedWoodType);
    }

    public static List<BlockArbFence> createIndividual(boolean fireproof) {
        return createIndividual(fireproof, EnumForestryWoodType.VALUES);
    }

    public static List<BlockArbFence> createIndividual(
            boolean fireproof,
            EnumForestryWoodType[] woodTypes) {

        List<BlockArbFence> blocks = new ArrayList<>();

        for (EnumForestryWoodType woodType : woodTypes) {
            blocks.add(new BlockArbFence(fireproof, 0, woodType) {
                @Override
                public PropertyForestryWoodType getVariant() {
                    return null;
                }
            });
        }

        return blocks;
    }

    @Override
    public EnumForestryWoodType getWoodType(int meta) {
        if (getFixedWoodType() != null) return getFixedWoodType();
        int variantCount = getVariant().getAllowedValues().size();
        int variantMeta = (meta % variantCount)
                + getBlockNumber() * VARIANTS_PER_BLOCK;

        return EnumForestryWoodType.byMetadata(variantMeta);
    }
}
