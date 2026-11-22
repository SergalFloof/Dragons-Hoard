
package dragonshoard.forestry.core.network;

import javax.annotation.Nullable;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.network.packets.PacketHandlerDummyClient;

/**
 * Packets sent from the server to the client.
 */
public enum PacketIdClient implements IPacketId {
    INVALID,

    // Core GUI
    ERROR_UPDATE,
    ERROR_UPDATE_ENTITY,
    GUI_UPDATE,
    GUI_UPDATE_ENTITY,
    GUI_LAYOUT_SELECT,
    GUI_ENERGY,
    SOCKET_UPDATE,

    // Core tile entities
    TILE_FORESTRY_UPDATE,
    ITEMSTACK_DISPLAY,
    FX_SIGNAL,
    TANK_LEVEL_UPDATE,

    // Core genome
    GENOME_TRACKER_UPDATE,

    // Factory
    WORKTABLE_MEMORY_UPDATE,
    WORKTABLE_CRAFTING_UPDATE,

    // Apiculture
    TILE_FORESTRY_ACTIVE,
    BEE_LOGIC_ACTIVE,
    BEE_LOGIC_ACTIVE_ENTITY,
    HABITAT_BIOME_POINTER,
    CANDLE_UPDATE,
    IMPRINT_SELECTION_RESPONSE,
    ALVERAY_CONTROLLER_CHANGE,

    // Arboriculture
    RIPENING_UPDATE,

    // Mail
    TRADING_ADDRESS_RESPONSE,
    LETTER_INFO_RESPONSE,
    POBOX_INFO_RESPONSE,

    // Climate
    UPDATE_CLIMATE,
    CLIMATE_LISTENER_UPDATE,
    CLIMATE_LISTENER_UPDATE_ENTITY,
    CLIMATE_PLAYER,

    // Sorting
    GUI_UPDATE_FILTER,
    CONTAINER_UPDATE,

    // JEI
    RECIPE_TRANSFER_UPDATE;

    public static final PacketIdClient[] VALUES = values();

    @OnlyIn(Dist.CLIENT)
    @Nullable
    private IForestryPacketHandlerClient packetHandler;

    @OnlyIn(Dist.CLIENT)
    public void setPacketHandler(IForestryPacketHandlerClient packetHandler) {
        this.packetHandler = packetHandler;
    }

    @OnlyIn(Dist.CLIENT)
    public IForestryPacketHandlerClient getPacketHandler() {
        if (packetHandler == null) {
            return PacketHandlerDummyClient.INSTANCE;
        }

        return packetHandler;
    }
}
