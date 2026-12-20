package dragonshoard.arboretum.apiculture;

import dragonshoard.arboretum.api.apiculture.DefaultBeeListener;
import dragonshoard.arboretum.apiculture.inventory.IApiaryInventory;

public class ApiaryBeeListener extends DefaultBeeListener {
	private final IApiary apiary;

	public ApiaryBeeListener(IApiary apiary) {
		this.apiary = apiary;
	}

	@Override
	public void wearOutEquipment(int amount) {
		IApiaryInventory apiaryInventory = apiary.getApiaryInventory();
		apiaryInventory.wearOutFrames(apiary, amount);
	}
}
