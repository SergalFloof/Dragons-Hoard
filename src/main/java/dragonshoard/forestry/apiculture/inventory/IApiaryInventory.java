package dragonshoard.forestry.apiculture.inventory;

import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IBeeHousingInventory;

public interface IApiaryInventory extends IBeeHousingInventory {
	void wearOutFrames(IBeeHousing beeHousing, int amount);
}
