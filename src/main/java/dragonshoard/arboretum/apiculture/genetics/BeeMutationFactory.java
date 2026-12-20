package dragonshoard.arboretum.apiculture.genetics;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.arboretum.api.apiculture.IBeeMutationBuilder;
import dragonshoard.arboretum.api.apiculture.IBeeMutationFactory;
import dragonshoard.arboretum.api.genetics.IAllele;

public class BeeMutationFactory implements IBeeMutationFactory {

	@Override
	public IBeeMutationBuilder createMutation(IAlleleBeeSpecies parentBee0, IAlleleBeeSpecies parentBee1, IAllele[] result, int chance) {
		BeeMutation beeMutation = new BeeMutation(parentBee0, parentBee1, result, chance);
		BeeManager.beeRoot.registerMutation(beeMutation);
		return beeMutation;
	}
}
