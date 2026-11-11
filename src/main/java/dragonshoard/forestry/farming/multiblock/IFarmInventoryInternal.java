package dragonshoard.forestry.farming.multiblock;

import dragonshoard.forestry.api.farming.IFarmInventory;

public interface IFarmInventoryInternal extends IFarmInventory {

	int getFertilizerValue();

	boolean useFertilizer();
}
