package dragonshoard.forestry.core.multiblock;

import dragonshoard.forestry.api.multiblock.IMultiblockLogicAlveary;
import dragonshoard.forestry.api.multiblock.IMultiblockLogicFactory;
import dragonshoard.forestry.api.multiblock.IMultiblockLogicFarm;
import dragonshoard.forestry.apiculture.multiblock.MultiblockLogicAlveary;
import dragonshoard.forestry.farming.multiblock.MultiblockLogicFarm;

public class MultiblockLogicFactory implements IMultiblockLogicFactory {

	@Override
	public IMultiblockLogicAlveary createAlvearyLogic() {
		return new MultiblockLogicAlveary();
	}

	@Override
	public IMultiblockLogicFarm createFarmLogic() {
		return new MultiblockLogicFarm();
	}
}
