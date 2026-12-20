package dragonshoard.arboretum.arboriculture.genetics;

import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.ITreeMutationBuilder;
import dragonshoard.arboretum.api.arboriculture.ITreeMutationFactory;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.IAllele;

public class TreeMutationFactory implements ITreeMutationFactory {

	@Override
	public ITreeMutationBuilder createMutation(IAlleleTreeSpecies parent0, IAlleleTreeSpecies parent1, IAllele[] result, int chance) {
		TreeMutation treeMutation = new TreeMutation(parent0, parent1, result, chance);
		TreeManager.treeRoot.registerMutation(treeMutation);
		return treeMutation;
	}
}
