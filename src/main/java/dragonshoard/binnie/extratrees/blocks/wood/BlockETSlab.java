
package dragonshoard.binnie.extratrees.blocks.wood;

import dragonshoard.binnie.extratrees.blocks.property.PropertyETWoodType;
import dragonshoard.binnie.extratrees.wood.EnumETLog;
import dragonshoard.forestry.arboriculture.blocks.BlockForestrySlab;
import dragonshoard.forestry.arboriculture.blocks.PropertyWoodType;

import java.util.ArrayList;
import java.util.List;

public abstract class BlockETSlab extends BlockForestrySlab<EnumETLog> {

    private BlockETSlab(boolean fireproof, int blockNumber) {
        super(fireproof, blockNumber);
    }

    public static List<BlockETSlab> create(boolean fireproof, boolean doubleSlab) {
        List<BlockETSlab> blocks = new ArrayList<>();

        PropertyETWoodType[] variants =
                PropertyETWoodType.create("variant", VARIANTS_PER_BLOCK, false);

        for (int i = 0; i < variants.length; i++) {
            PropertyETWoodType variant = variants[i];

            BlockETSlab block = new BlockETSlab(fireproof, i) {
                @Override
                public PropertyWoodType<EnumETLog> getVariant() {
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

    @Override
    public EnumETLog getWoodType(int meta) {
        // Clear the legacy top/bottom slab bit.
        meta &= ~8;

        int variantCount = getVariant().getAllowedValues().size();
        int variantMeta = (meta % variantCount)
                + getBlockNumber() * VARIANTS_PER_BLOCK;

        return EnumETLog.byMetadata(variantMeta);
    }
}
