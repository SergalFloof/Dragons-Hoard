package dragonshoard.arboretum.apiculture.network;

import dragonshoard.arboretum.apiculture.network.packets.PacketAlvearyChange;
import dragonshoard.arboretum.apiculture.network.packets.PacketBeeLogicActive;
import dragonshoard.arboretum.apiculture.network.packets.PacketBeeLogicActiveEntity;
import dragonshoard.arboretum.apiculture.network.packets.PacketBeeLogicEntityRequest;
import dragonshoard.arboretum.apiculture.network.packets.PacketCandleUpdate;
import dragonshoard.arboretum.apiculture.network.packets.PacketHabitatBiomePointer;
import dragonshoard.arboretum.apiculture.network.packets.PacketImprintSelectionResponse;
import dragonshoard.arboretum.core.network.IPacketRegistry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.arboretum.core.network.PacketIdServer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PacketRegistryApiculture implements IPacketRegistry {
	@Override
	public void registerPacketsServer() {
		PacketIdServer.BEE_LOGIC_ACTIVE_ENTITY_REQUEST.setPacketHandler(new PacketBeeLogicEntityRequest.Handler());
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void registerPacketsClient() {
		PacketIdClient.IMPRINT_SELECTION_RESPONSE.setPacketHandler(new PacketImprintSelectionResponse.Handler());
		PacketIdClient.BEE_LOGIC_ACTIVE.setPacketHandler(new PacketBeeLogicActive.Handler());
		PacketIdClient.BEE_LOGIC_ACTIVE_ENTITY.setPacketHandler(new PacketBeeLogicActiveEntity.Handler());
		PacketIdClient.HABITAT_BIOME_POINTER.setPacketHandler(new PacketHabitatBiomePointer.Handler());
		PacketIdClient.CANDLE_UPDATE.setPacketHandler(new PacketCandleUpdate.Handler());
		PacketIdClient.ALVERAY_CONTROLLER_CHANGE.setPacketHandler(new PacketAlvearyChange.Handler());
	}
}
