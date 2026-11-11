package dragonshoard.forestry.factory.network;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.core.network.PacketIdServer;
import dragonshoard.forestry.factory.network.packets.PacketRecipeTransferRequest;
import dragonshoard.forestry.factory.network.packets.PacketRecipeTransferUpdate;

public class PacketRegistryFactory implements IPacketRegistry {
	@Override
	public void registerPacketsServer() {
		PacketIdServer.RECIPE_TRANSFER_REQUEST.setPacketHandler(new PacketRecipeTransferRequest.Handler());
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerPacketsClient() {
		PacketIdClient.RECIPE_TRANSFER_UPDATE.setPacketHandler(new PacketRecipeTransferUpdate.Handler());
	}
}
