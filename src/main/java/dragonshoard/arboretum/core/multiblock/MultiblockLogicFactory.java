package dragonshoard.arboretum.core.multiblock;

import dragonshoard.arboretum.api.multiblock.IMultiblockLogicAlveary;
import dragonshoard.arboretum.api.multiblock.IMultiblockLogicFactory;
import dragonshoard.arboretum.api.multiblock.IMultiblockLogicFarm;
import dragonshoard.arboretum.apiculture.multiblock.MultiblockLogicAlveary;
import dragonshoard.arboretum.farming.multiblock.MultiblockLogicFarm;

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
