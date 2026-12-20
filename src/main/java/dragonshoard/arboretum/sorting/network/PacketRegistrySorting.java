package dragonshoard.arboretum.sorting.network;

import dragonshoard.arboretum.core.network.IPacketRegistry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.arboretum.core.network.PacketIdServer;
import dragonshoard.arboretum.sorting.network.packets.PacketFilterChangeGenome;
import dragonshoard.arboretum.sorting.network.packets.PacketFilterChangeRule;
import dragonshoard.arboretum.sorting.network.packets.PacketGuiFilterUpdate;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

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
