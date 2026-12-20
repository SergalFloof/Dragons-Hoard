package dragonshoard.arboretum.core.network;


import dragonshoard.arboretum.core.network.packets.PacketHandlerDummyServer;

/**
 * Packets sent to the server from the client
 */
public enum PacketIdServer implements IPacketId {
	INVALID,

	// Core Gui
	GUI_SELECTION_REQUEST,
	PIPETTE_CLICK,
	CHIPSET_CLICK,
	SOLDERING_IRON_CLICK,

	//Database
	INSERT_ITEM,
	EXTRACT_ITEM,

	// Sorting
	FILTER_CHANGE_RULE,
	FILTER_CHANGE_GENOME,

	// Climate
	SELECT_CLIMATE_TARGETED,
	CLIMATE_LISTENER_UPDATE_REQUEST,
	CLIMATE_LISTENER_UPDATE_REQUEST_ENTITY,

	// JEI
	WORKTABLE_RECIPE_REQUEST,
	RECIPE_TRANSFER_REQUEST,

	// Apiculture
	BEE_LOGIC_ACTIVE_ENTITY_REQUEST,

	// Core GUI actions
	GUI_ACTION;

	public static final PacketIdServer[] VALUES = values();

	private IForestryPacketHandlerServer packetHandler;

	PacketIdServer() {
		this.packetHandler = PacketHandlerDummyServer.INSTANCE;
	}

	public void setPacketHandler(IForestryPacketHandlerServer packetHandler) {
		this.packetHandler = packetHandler;
	}

	public IForestryPacketHandlerServer getPacketHandler() {
		return packetHandler;
	}
}
