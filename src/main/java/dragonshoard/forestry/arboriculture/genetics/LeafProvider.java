
package dragonshoard.forestry.arboriculture.genetics;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ILeafProvider;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.registration.BlockRegistration;

public class LeafProvider implements ILeafProvider {

    @Nullable
    private IAlleleTreeSpecies treeSpecies;

    @Override
    public void init(IAlleleTreeSpecies treeSpecies) {
        this.treeSpecies = treeSpecies;
    }

    @Override
    public ItemStack getDecorativeLeaves() {
        IAllele allele = treeSpecies;

        if (allele == null) {
            allele = TreeDefinition.Oak.getTemplate()[
                    EnumTreeChromosome.SPECIES.ordinal()
            ];
        }

        return BlockRegistration.getDecorativeLeaves(allele.getUID());
    }
}
