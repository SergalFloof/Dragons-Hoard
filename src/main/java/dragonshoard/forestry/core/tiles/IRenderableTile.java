package dragonshoard.forestry.core.tiles;

import dragonshoard.forestry.core.render.TankRenderInfo;

public interface IRenderableTile {
	TankRenderInfo getResourceTankInfo();

	TankRenderInfo getProductTankInfo();
}
