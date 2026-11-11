
package dragonshoard.forestry.arboriculture.render;

import java.util.Map;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.arboriculture.blocks.BlockSapling;
import dragonshoard.forestry.core.render.ForestryStateMapper;

@OnlyIn(Dist.CLIENT)
public class SaplingStateMapper extends ForestryStateMapper {


    public Map<BlockState, ModelResourceLocation> putStateModelLocations(Block block) {
        for (IAllele allele : AlleleManager.alleleRegistry.getRegisteredAlleles().values()) {
            if (allele instanceof IAlleleTreeSpecies tree) {
                BlockState state = block.defaultBlockState()
                        .setValue(BlockSapling.TREE, tree);

                ModelResourceLocation modelLocation = tree.getGermlingModel(
                		dragonshoard.forestry.api.arboriculture.EnumGermlingType.SAPLING
                );

                if (modelLocation != null) {
                    mapStateModelLocations.put(state, modelLocation);
                }
            }
        }

        return mapStateModelLocations;
    }
}
