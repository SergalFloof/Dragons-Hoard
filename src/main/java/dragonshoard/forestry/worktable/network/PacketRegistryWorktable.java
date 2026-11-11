package dragonshoard.forestry.worktable.network;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.core.network.PacketIdServer;
import dragonshoard.forestry.worktable.network.packets.PacketWorktableMemoryUpdate;
import dragonshoard.forestry.worktable.network.packets.PacketWorktableRecipeRequest;
import dragonshoard.forestry.worktable.network.packets.PacketWorktableRecipeUpdate;

public class PacketRegistryWorktable implements IPacketRegistry {
	@Override
	public void registerPacketsServer() {
		PacketIdServer.WORKTABLE_RECIPE_REQUEST.setPacketHandler(new PacketWorktableRecipeRequest.Handler());
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerPacketsClient() {
		PacketIdClient.WORKTABLE_MEMORY_UPDATE.setPacketHandler(new PacketWorktableMemoryUpdate.Handler());
		PacketIdClient.WORKTABLE_CRAFTING_UPDATE.setPacketHandler(new PacketWorktableRecipeUpdate.Handler());
	}
}
