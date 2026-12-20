package dragonshoard.arboretum.farming.multiblock;

import dragonshoard.arboretum.core.multiblock.IMultiblockSizeLimits;

class FarmMultiblockSizeLimits implements IMultiblockSizeLimits {
	public static final FarmMultiblockSizeLimits instance = new FarmMultiblockSizeLimits();

	private FarmMultiblockSizeLimits() {

	}

	@Override
	public int getMinimumNumberOfBlocksForAssembledMachine() {
		return 3 * 3 * 4;
	}

	@Override
	public int getMaximumXSize() {
		return 5;
	}

	@Override
	public int getMaximumZSize() {
		return 5;
	}

	@Override
	public int getMaximumYSize() {
		return 4;
	}

	@Override
	public int getMinimumXSize() {
		return 3;
	}

	@Override
	public int getMinimumZSize() {
		return 3;
	}

	@Override
	public int getMinimumYSize() {
		return 4;
	}
}
