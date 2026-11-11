package dragonshoard.forestry.apiculture.network;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.apiculture.network.packets.PacketAlvearyChange;
import dragonshoard.forestry.apiculture.network.packets.PacketBeeLogicActive;
import dragonshoard.forestry.apiculture.network.packets.PacketBeeLogicActiveEntity;
import dragonshoard.forestry.apiculture.network.packets.PacketBeeLogicEntityRequest;
import dragonshoard.forestry.apiculture.network.packets.PacketCandleUpdate;
import dragonshoard.forestry.apiculture.network.packets.PacketHabitatBiomePointer;
import dragonshoard.forestry.apiculture.network.packets.PacketImprintSelectionResponse;
import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.core.network.PacketIdServer;

public class PacketRegistryApiculture implements IPacketRegistry {
	@Override
	public void registerPacketsServer() {
		PacketIdServer.BEE_LOGIC_ACTIVE_ENTITY_REQUEST.setPacketHandler(new PacketBeeLogicEntityRequest.Handler());
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerPacketsClient() {
		PacketIdClient.IMPRINT_SELECTION_RESPONSE.setPacketHandler(new PacketImprintSelectionResponse.Handler());
		PacketIdClient.BEE_LOGIC_ACTIVE.setPacketHandler(new PacketBeeLogicActive.Handler());
		PacketIdClient.BEE_LOGIC_ACTIVE_ENTITY.setPacketHandler(new PacketBeeLogicActiveEntity.Handler());
		PacketIdClient.HABITAT_BIOME_POINTER.setPacketHandler(new PacketHabitatBiomePointer.Handler());
		PacketIdClient.CANDLE_UPDATE.setPacketHandler(new PacketCandleUpdate.Handler());
		PacketIdClient.ALVERAY_CONTROLLER_CHANGE.setPacketHandler(new PacketAlvearyChange.Handler());
	}
}
