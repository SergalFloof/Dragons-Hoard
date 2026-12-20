package dragonshoard.arboretum.farming.multiblock;

import dragonshoard.arboretum.api.farming.IFarmInventory;

public interface IFarmInventoryInternal extends IFarmInventory {

	int getFertilizerValue();

	boolean useFertilizer();
}
