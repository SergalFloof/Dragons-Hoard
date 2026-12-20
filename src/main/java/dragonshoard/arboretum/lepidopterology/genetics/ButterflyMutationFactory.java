package dragonshoard.arboretum.lepidopterology.genetics;

import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.arboretum.api.lepidopterology.IButterflyMutationBuilder;
import dragonshoard.arboretum.api.lepidopterology.IButterflyMutationFactory;

public class ButterflyMutationFactory implements IButterflyMutationFactory {

	@Override
	public IButterflyMutationBuilder createMutation(IAlleleButterflySpecies parentButterfly0, IAlleleButterflySpecies parentButterfly1, IAllele[] result, int chance) {
		ButterflyMutation butterflyMutation = new ButterflyMutation(parentButterfly0, parentButterfly1, result, chance);
		ButterflyManager.butterflyRoot.registerMutation(butterflyMutation);
		return butterflyMutation;
	}

}
