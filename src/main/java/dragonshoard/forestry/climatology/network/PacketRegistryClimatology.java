package forestry.climatology.network;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import forestry.climatology.network.packets.PacketSelectClimateTargeted;
import forestry.core.network.IPacketRegistry;
import forestry.core.network.PacketIdServer;

public class PacketRegistryClimatology implements IPacketRegistry {
	@Override
	public void registerPacketsServer() {
		PacketIdServer.SELECT_CLIMATE_TARGETED.setPacketHandler(new PacketSelectClimateTargeted.Handler());
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerPacketsClient() {
	}
}
