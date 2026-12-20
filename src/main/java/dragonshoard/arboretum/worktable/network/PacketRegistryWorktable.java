package dragonshoard.arboretum.worktable.network;

import dragonshoard.arboretum.core.network.IPacketRegistry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.arboretum.core.network.PacketIdServer;
import dragonshoard.arboretum.worktable.network.packets.PacketWorktableMemoryUpdate;
import dragonshoard.arboretum.worktable.network.packets.PacketWorktableRecipeRequest;
import dragonshoard.arboretum.worktable.network.packets.PacketWorktableRecipeUpdate;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PacketRegistryWorktable implements IPacketRegistry {
	@Override
	public void registerPacketsServer() {
		PacketIdServer.WORKTABLE_RECIPE_REQUEST.setPacketHandler(new PacketWorktableRecipeRequest.Handler());
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void registerPacketsClient() {
		PacketIdClient.WORKTABLE_MEMORY_UPDATE.setPacketHandler(new PacketWorktableMemoryUpdate.Handler());
		PacketIdClient.WORKTABLE_CRAFTING_UPDATE.setPacketHandler(new PacketWorktableRecipeUpdate.Handler());
	}
}
