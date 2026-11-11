package dragonshoard.forestry.lepidopterology.genetics;

import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.forestry.api.lepidopterology.IButterflyMutationBuilder;
import dragonshoard.forestry.api.lepidopterology.IButterflyMutationFactory;

public class ButterflyMutationFactory implements IButterflyMutationFactory {

	@Override
	public IButterflyMutationBuilder createMutation(IAlleleButterflySpecies parentButterfly0, IAlleleButterflySpecies parentButterfly1, IAllele[] result, int chance) {
		ButterflyMutation butterflyMutation = new ButterflyMutation(parentButterfly0, parentButterfly1, result, chance);
		ButterflyManager.butterflyRoot.registerMutation(butterflyMutation);
		return butterflyMutation;
	}

}
