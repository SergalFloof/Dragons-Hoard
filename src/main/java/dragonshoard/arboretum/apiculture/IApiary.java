package dragonshoard.arboretum.apiculture;

import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.apiculture.inventory.IApiaryInventory;

public interface IApiary extends IBeeHousing {
	IApiaryInventory getApiaryInventory();
}
