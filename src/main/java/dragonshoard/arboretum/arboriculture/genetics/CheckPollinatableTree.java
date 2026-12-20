
package dragonshoard.arboretum.arboriculture.genetics;

import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.genetics.ICheckPollinatable;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.apiculture.ModuleApiculture;

public class CheckPollinatableTree implements ICheckPollinatable {

    private final ITree tree;

    public CheckPollinatableTree(ITree tree) {
        this.tree = tree;
    }

    @Override
    public String getPlantType() {
        return tree.getGenome().getPrimary().getPlantType();
    }

    @Override
    public ITree getPollen() {
        return tree;
    }

    @Override
    public boolean canMateWith(IIndividual pollen) {
        return pollen instanceof ITree
                && tree.getMate() == null
                && (ModuleApiculture.doSelfPollination
                    || !tree.isGeneticEqual(pollen));
    }

    @Override
    public boolean isPollinated() {
        return tree.getMate() != null;
    }
}
