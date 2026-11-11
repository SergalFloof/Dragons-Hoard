package dragonshoard.forestry.database.network;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.core.network.PacketIdServer;
import dragonshoard.forestry.database.network.packets.PacketExtractItem;
import dragonshoard.forestry.database.network.packets.PacketInsertItem;

public class PacketRegistryDatabase implements IPacketRegistry {
	@Override
	public void registerPacketsServer() {
		PacketIdServer.INSERT_ITEM.setPacketHandler(new PacketInsertItem.Handler());
		PacketIdServer.EXTRACT_ITEM.setPacketHandler(new PacketExtractItem.Handler());
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerPacketsClient() {
	}
}
