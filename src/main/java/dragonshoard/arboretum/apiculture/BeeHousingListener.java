package dragonshoard.arboretum.apiculture;

import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.genetics.IIndividual;

public class BeeHousingListener implements IBeeListener {
	private final IBeeHousing beeHousing;

	public BeeHousingListener(IBeeHousing beeHousing) {
		this.beeHousing = beeHousing;
	}

	@Override
	public void wearOutEquipment(int amount) {
		for (IBeeListener beeListener : beeHousing.getBeeListeners()) {
			beeListener.wearOutEquipment(amount);
		}
	}

	@Override
	public void onQueenDeath() {
		for (IBeeListener beeListener : beeHousing.getBeeListeners()) {
			beeListener.onQueenDeath();
		}
	}

	@Override
	public boolean onPollenRetrieved(IIndividual pollen) {
		for (IBeeListener beeListener : beeHousing.getBeeListeners()) {
			if (beeListener.onPollenRetrieved(pollen)) {
				return true;
			}
		}

		return false;
	}

}
