package dragonshoard.binnie.extratrees.proxy;

import dragonshoard.binnie.core.proxy.IProxyCore;
import net.minecraft.block.Block;

public interface IExtraTreeProxy extends IProxyCore {
	void setCustomStateMapper(String name, Block block);
}
