
package dragonshoard.arboretum.arboriculture.genetics;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.EnumTreeChromosome;
import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.ILeafProvider;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.registration.BlockRegistration;
import net.minecraft.world.item.ItemStack;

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
