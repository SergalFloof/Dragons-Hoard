package dragonshoard.forestry.sorting.network;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.core.network.PacketIdServer;
import dragonshoard.forestry.sorting.network.packets.PacketFilterChangeGenome;
import dragonshoard.forestry.sorting.network.packets.PacketFilterChangeRule;
import dragonshoard.forestry.sorting.network.packets.PacketGuiFilterUpdate;

public class PacketRegistrySorting implements IPacketRegistry {
	@Override
	public void registerPacketsServer() {
		PacketIdServer.FILTER_CHANGE_RULE.setPacketHandler(new PacketFilterChangeRule.Handler());
		PacketIdServer.FILTER_CHANGE_GENOME.setPacketHandler(new PacketFilterChangeGenome.Handler());
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public void registerPacketsClient() {
		PacketIdClient.GUI_UPDATE_FILTER.setPacketHandler(new PacketGuiFilterUpdate.Handler());
	}
}
