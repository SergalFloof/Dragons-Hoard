package dragonshoard.arboretum.climatology.network;

import dragonshoard.arboretum.climatology.network.packets.PacketSelectClimateTargeted;
import dragonshoard.arboretum.core.network.IPacketRegistry;
import dragonshoard.arboretum.core.network.PacketIdServer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PacketRegistryClimatology implements IPacketRegistry {
	@Override
	public void registerPacketsServer() {
		PacketIdServer.SELECT_CLIMATE_TARGETED.setPacketHandler(new PacketSelectClimateTargeted.Handler());
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void registerPacketsClient() {
	}
}
