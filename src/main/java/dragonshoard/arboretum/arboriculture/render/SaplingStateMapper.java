
package dragonshoard.arboretum.arboriculture.render;

import java.util.Map;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.arboriculture.blocks.BlockSapling;
import dragonshoard.core.client.render.BlockStateMapper;

@OnlyIn(Dist.CLIENT)
public class SaplingStateMapper extends BlockStateMapper {


    public Map<BlockState, ModelResourceLocation> putStateModelLocations(Block block) {
        for (IAllele allele : AlleleManager.alleleRegistry.getRegisteredAlleles().values()) {
            if (allele instanceof IAlleleTreeSpecies tree) {
                BlockState state = block.defaultBlockState()
                        .setValue(BlockSapling.TREE, tree);

                ModelResourceLocation modelLocation = tree.getGermlingModel(
                		dragonshoard.arboretum.api.arboriculture.EnumGermlingType.SAPLING
                );

                if (modelLocation != null) {
                    mapStateModelLocations.put(state, modelLocation);
                }
            }
        }

        return mapStateModelLocations;
    }
}
