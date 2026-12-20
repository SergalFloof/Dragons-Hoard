package dragonshoard.arboretum.api.multiblock;

/**
 * Creates new instances of IMultiblockLogic.
 * Each IMultiblockComponent needs its own instance of IMultiblockLogic.
 */
public interface IMultiblockLogicFactory {
	IMultiblockLogicAlveary createAlvearyLogic();

	IMultiblockLogicFarm createFarmLogic();
}
