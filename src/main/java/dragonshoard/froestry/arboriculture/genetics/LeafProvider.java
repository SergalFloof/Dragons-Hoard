
package forestry.arboriculture.genetics;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;

import forestry.api.arboriculture.EnumTreeChromosome;
import forestry.api.arboriculture.IAlleleTreeSpecies;
import forestry.api.arboriculture.ILeafProvider;
import forestry.api.genetics.IAllele;
import forestry.registration.BlockRegistration;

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
