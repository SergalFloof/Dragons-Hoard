package dragonshoard.arboretum.api.multiblock;

public interface IMultiblockLogicAlveary extends IMultiblockLogic {
	/**
	 * @return the multiblock controller for this logic
	 */
	@Override
	IAlvearyController getController();
}
