package dragonshoard.arboretum.core.tiles;

import dragonshoard.arboretum.core.render.TankRenderInfo;

public interface IRenderableTile {
	TankRenderInfo getResourceTankInfo();

	TankRenderInfo getProductTankInfo();
}
