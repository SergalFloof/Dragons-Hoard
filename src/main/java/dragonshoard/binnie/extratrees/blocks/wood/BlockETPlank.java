
package dragonshoard.binnie.extratrees.blocks.wood;

import dragonshoard.binnie.extratrees.blocks.property.PropertyETWoodType;
import dragonshoard.binnie.extratrees.wood.EnumETLog;
import dragonshoard.forestry.arboriculture.blocks.BlockForestryPlanks;

import java.util.ArrayList;
import java.util.List;

public abstract class BlockETPlank extends BlockForestryPlanks<EnumETLog> {

    private BlockETPlank(boolean fireproof, int blockNumber) {
        super(fireproof, blockNumber);
    }

    public static List<BlockETPlank> create(boolean fireproof) {
        List<BlockETPlank> blocks = new ArrayList<>();

        PropertyETWoodType[] variants =
                PropertyETWoodType.create("variant", VARIANTS_PER_BLOCK, false);

        for (int i = 0; i < variants.length; i++) {
            PropertyETWoodType variant = variants[i];

            BlockETPlank block = new BlockETPlank(fireproof, i) {
                @Override
                public PropertyETWoodType getVariant() {
                    return variant;
                }
            };

            blocks.add(block);
        }

        return blocks;
    }

    @Override
    public EnumETLog getWoodType(int meta) {
        int variantCount = getVariant().getAllowedValues().size();
        int variantMeta = (meta % variantCount)
                + getBlockNumber() * VARIANTS_PER_BLOCK;

        return EnumETLog.byMetadata(variantMeta);
    }
}
