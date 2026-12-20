package dragonshoard.arboretum.arboriculture.proxy;

import dragonshoard.arboretum.arboriculture.IWoodTyped;
import net.minecraft.world.level.block.Block;

public class ProxyArboriculture {

	public void initializeModels() {
	}

	public int getFoliageColorBasic() {
		return 4764952;
	}

	public int getFoliageColorBirch() {
		return 8431445;
	}

	public int getFoliageColorPine() {
		return 6396257;
	}

	public <T extends Block & IWoodTyped> void registerWoodModel(T woodTyped, boolean withVariants) {
	}
}
