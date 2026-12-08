package dragonshoard.forestry.arboriculture.network;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.core.network.PacketIdClient;

public class PacketRegistryArboriculture implements IPacketRegistry {
	@Override
	public void registerPacketsServer() {

	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void registerPacketsClient() {
		PacketIdClient.RIPENING_UPDATE.setPacketHandler(new PacketRipeningUpdate.Handler());
	}
}
