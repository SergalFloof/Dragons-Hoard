package dragonshoard.arboretum.api.lepidopterology;

import dragonshoard.arboretum.api.genetics.IBreedingTracker;

public interface ILepidopteristTracker extends IBreedingTracker {

	void registerCatch(IButterfly butterfly);

}
