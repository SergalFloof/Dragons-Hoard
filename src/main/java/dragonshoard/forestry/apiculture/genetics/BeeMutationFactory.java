package dragonshoard.forestry.apiculture.genetics;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IBeeMutationBuilder;
import dragonshoard.forestry.api.apiculture.IBeeMutationFactory;
import dragonshoard.forestry.api.genetics.IAllele;

public class BeeMutationFactory implements IBeeMutationFactory {

	@Override
	public IBeeMutationBuilder createMutation(IAlleleBeeSpecies parentBee0, IAlleleBeeSpecies parentBee1, IAllele[] result, int chance) {
		BeeMutation beeMutation = new BeeMutation(parentBee0, parentBee1, result, chance);
		BeeManager.beeRoot.registerMutation(beeMutation);
		return beeMutation;
	}
}
