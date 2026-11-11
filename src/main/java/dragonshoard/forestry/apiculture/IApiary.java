package dragonshoard.forestry.apiculture;

import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.apiculture.inventory.IApiaryInventory;

public interface IApiary extends IBeeHousing {
	IApiaryInventory getApiaryInventory();
}
