package forestry.core.tiles;

import forestry.api.core.ILocatable;
import forestry.core.fluids.ITankManager;

public interface ILiquidTankTile extends ILocatable {
	ITankManager getTankManager();
}
