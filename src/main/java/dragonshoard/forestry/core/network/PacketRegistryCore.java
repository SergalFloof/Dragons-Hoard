
package dragonshoard.forestry.core.network;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.forestry.botany.network.PacketFieldKit;
import dragonshoard.forestry.climatology.network.packets.PacketSelectClimateTargeted;
import dragonshoard.forestry.core.network.packets.PacketActiveUpdate;
import dragonshoard.forestry.core.network.packets.PacketChipsetClick;
import dragonshoard.forestry.core.network.packets.PacketClimateListenerUpdate;
import dragonshoard.forestry.core.network.packets.PacketClimateListenerUpdateEntity;
import dragonshoard.forestry.core.network.packets.PacketClimateListenerUpdateEntityRequest;
import dragonshoard.forestry.core.network.packets.PacketClimateListenerUpdateRequest;
import dragonshoard.forestry.core.network.packets.PacketClimatePlayer;
import dragonshoard.forestry.core.network.packets.PacketClimateUpdate;
import dragonshoard.forestry.core.network.packets.PacketErrorUpdate;
import dragonshoard.forestry.core.network.packets.PacketErrorUpdateEntity;
import dragonshoard.forestry.core.network.packets.PacketFXSignal;
import dragonshoard.forestry.core.network.packets.PacketGenomeTrackerSync;
import dragonshoard.forestry.core.network.packets.PacketGuiAction;
import dragonshoard.forestry.core.network.packets.PacketGuiEnergy;
import dragonshoard.forestry.core.network.packets.PacketGuiLayoutSelect;
import dragonshoard.forestry.core.network.packets.PacketGuiSelectRequest;
import dragonshoard.forestry.core.network.packets.PacketGuiUpdate;
import dragonshoard.forestry.core.network.packets.PacketGuiUpdateEntity;
import dragonshoard.forestry.core.network.packets.PacketItemStackDisplay;
import dragonshoard.forestry.core.network.packets.PacketPipetteClick;
import dragonshoard.forestry.core.network.packets.PacketSocketUpdate;
import dragonshoard.forestry.core.network.packets.PacketSolderingIronClick;
import dragonshoard.forestry.core.network.packets.PacketTankLevelUpdate;
import dragonshoard.forestry.core.network.packets.PacketTileStream;
import dragonshoard.forestry.core.network.packets.PacketContainerUpdate;

public class PacketRegistryCore implements IPacketRegistry {

    @Override
    public void registerPacketsServer() {
        PacketIdServer.GUI_SELECTION_REQUEST.setPacketHandler(
                new PacketGuiSelectRequest.Handler());
        PacketIdServer.PIPETTE_CLICK.setPacketHandler(
                new PacketPipetteClick.Handler());
        PacketIdServer.CHIPSET_CLICK.setPacketHandler(
                new PacketChipsetClick.Handler());
        PacketIdServer.SOLDERING_IRON_CLICK.setPacketHandler(
                new PacketSolderingIronClick.Handler());
        PacketIdServer.SELECT_CLIMATE_TARGETED.setPacketHandler(
                new PacketSelectClimateTargeted.Handler());
        PacketIdServer.CLIMATE_LISTENER_UPDATE_REQUEST.setPacketHandler(
                new PacketClimateListenerUpdateRequest.Handler());
        PacketIdServer.CLIMATE_LISTENER_UPDATE_REQUEST_ENTITY.setPacketHandler(
                new PacketClimateListenerUpdateEntityRequest.Handler());
        PacketIdServer.GUI_ACTION.setPacketHandler(
                new PacketGuiAction.Handler());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPacketsClient() {
        PacketIdClient.ERROR_UPDATE.setPacketHandler(
                new PacketErrorUpdate.Handler());
        PacketIdClient.ERROR_UPDATE_ENTITY.setPacketHandler(
                new PacketErrorUpdateEntity.Handler());
        PacketIdClient.GUI_UPDATE.setPacketHandler(
                new PacketGuiUpdate.Handler());
        PacketIdClient.GUI_UPDATE_ENTITY.setPacketHandler(
                new PacketGuiUpdateEntity.Handler());
        PacketIdClient.GUI_LAYOUT_SELECT.setPacketHandler(
                new PacketGuiLayoutSelect.Handler());
        PacketIdClient.GUI_ENERGY.setPacketHandler(
                new PacketGuiEnergy.Handler());
        PacketIdClient.SOCKET_UPDATE.setPacketHandler(
                new PacketSocketUpdate.Handler());
        PacketIdClient.TILE_FORESTRY_UPDATE.setPacketHandler(
                new PacketTileStream.Handler());
        PacketIdClient.TILE_FORESTRY_ACTIVE.setPacketHandler(
                new PacketActiveUpdate.Handler());
        PacketIdClient.ITEMSTACK_DISPLAY.setPacketHandler(
                new PacketItemStackDisplay.Handler());
        PacketIdClient.FX_SIGNAL.setPacketHandler(
                new PacketFXSignal.Handler());
        PacketIdClient.TANK_LEVEL_UPDATE.setPacketHandler(
                new PacketTankLevelUpdate.Handler());
        PacketIdClient.GENOME_TRACKER_UPDATE.setPacketHandler(
                new PacketGenomeTrackerSync.Handler());
        PacketIdClient.UPDATE_CLIMATE.setPacketHandler(
                new PacketClimateUpdate.Handler());
        PacketIdClient.CLIMATE_LISTENER_UPDATE.setPacketHandler(
                new PacketClimateListenerUpdate.Handler());
        PacketIdClient.CLIMATE_LISTENER_UPDATE_ENTITY.setPacketHandler(
                new PacketClimateListenerUpdateEntity.Handler());
        PacketIdClient.CLIMATE_PLAYER.setPacketHandler(
                new PacketClimatePlayer.Handler());
        PacketIdClient.CONTAINER_UPDATE.setPacketHandler(
                new PacketContainerUpdate.Handler());
        PacketIdClient.FIELD_KIT.setPacketHandler(
                new PacketFieldKit.Handler());
    }
}
