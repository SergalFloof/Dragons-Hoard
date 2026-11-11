package dragonshoard.forestry.arboriculture.genetics;

import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ITreeMutationBuilder;
import dragonshoard.forestry.api.arboriculture.ITreeMutationFactory;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.IAllele;

public class TreeMutationFactory implements ITreeMutationFactory {

	@Override
	public ITreeMutationBuilder createMutation(IAlleleTreeSpecies parent0, IAlleleTreeSpecies parent1, IAllele[] result, int chance) {
		TreeMutation treeMutation = new TreeMutation(parent0, parent1, result, chance);
		TreeManager.treeRoot.registerMutation(treeMutation);
		return treeMutation;
	}
}
