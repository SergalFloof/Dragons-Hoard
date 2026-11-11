package dragonshoard.forestry.api.lepidopterology;

import dragonshoard.forestry.api.genetics.IBreedingTracker;

public interface ILepidopteristTracker extends IBreedingTracker {

	void registerCatch(IButterfly butterfly);

}
