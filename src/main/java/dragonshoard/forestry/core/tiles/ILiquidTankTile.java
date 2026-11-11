package dragonshoard.forestry.core.tiles;

import dragonshoard.forestry.api.core.ILocatable;
import dragonshoard.forestry.core.fluids.ITankManager;

public interface ILiquidTankTile extends ILocatable {
	ITankManager getTankManager();
}
