package dragonshoard.arboretum.apiculture.inventory;

import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeHousingInventory;

public interface IApiaryInventory extends IBeeHousingInventory {
	void wearOutFrames(IBeeHousing beeHousing, int amount);
}
