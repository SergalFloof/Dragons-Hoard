package dragonshoard.forestry.apiculture;

import dragonshoard.forestry.api.apiculture.DefaultBeeListener;
import dragonshoard.forestry.apiculture.inventory.IApiaryInventory;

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
