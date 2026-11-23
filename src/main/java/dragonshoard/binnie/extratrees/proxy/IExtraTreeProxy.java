package dragonshoard.binnie.extratrees.proxy;

import dragonshoard.forestry.core.proxy.IProxyCore;
import net.minecraft.world.level.block.Block;


public interface IExtraTreeProxy extends IProxyCore {
	void setCustomStateMapper(String name, Block block);
}
