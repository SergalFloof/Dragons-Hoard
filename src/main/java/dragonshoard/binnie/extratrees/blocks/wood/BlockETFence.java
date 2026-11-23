
package dragonshoard.binnie.extratrees.blocks.wood;

import dragonshoard.binnie.extratrees.blocks.property.PropertyETWoodType;
import dragonshoard.binnie.extratrees.wood.EnumETLog;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.IStateMapperRegister;
import dragonshoard.forestry.arboriculture.IWoodTyped;
import dragonshoard.forestry.arboriculture.blocks.BlockForestryFence;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import java.util.ArrayList;
import java.util.List;

public abstract class BlockETFence
        extends BlockForestryFence<EnumETLog>
        implements IWoodTyped, IItemModelRegister, IStateMapperRegister {

    protected BlockETFence(boolean fireproof, int blockNumber) {
        super(fireproof, blockNumber);
    }

    public static List<BlockETFence> create(boolean fireproof) {
        List<BlockETFence> blocks = new ArrayList<>();

        PropertyETWoodType[] variants =
                PropertyETWoodType.create("variant", VARIANTS_PER_BLOCK);

        for (int i = 0; i < variants.length; i++) {
            PropertyETWoodType variant = variants[i];

            BlockETFence block = new BlockETFence(fireproof, i) {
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
    public abstract PropertyETWoodType getVariant();

    @Override
    public EnumETLog getWoodType(int meta) {
        int variantCount = getVariant().getAllowedValues().size();

        int variantMeta = (meta % variantCount)
                + getBlockNumber() * VARIANTS_PER_BLOCK;

        return EnumETLog.byMetadata(variantMeta);
    }
    
    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        // Models are loaded through the modern resource system.
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerStateMapper() {
        // Modern blockstates are handled through blockstate JSON files.
    }
}
