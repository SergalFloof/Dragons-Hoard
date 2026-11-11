package forestry.arboriculture.genetics;

import forestry.api.arboriculture.IAlleleTreeSpecies;
import forestry.api.arboriculture.ITreeMutationBuilder;
import forestry.api.arboriculture.ITreeMutationFactory;
import forestry.api.arboriculture.TreeManager;
import forestry.api.genetics.IAllele;

public class TreeMutationFactory implements ITreeMutationFactory {

	@Override
	public ITreeMutationBuilder createMutation(IAlleleTreeSpecies parent0, IAlleleTreeSpecies parent1, IAllele[] result, int chance) {
		TreeMutation treeMutation = new TreeMutation(parent0, parent1, result, chance);
		TreeManager.treeRoot.registerMutation(treeMutation);
		return treeMutation;
	}
}
