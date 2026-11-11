package dragonshoard.forestry.core.network;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface IPacketRegistry {
	void registerPacketsServer();

	@SideOnly(Side.CLIENT)
	void registerPacketsClient();
}
