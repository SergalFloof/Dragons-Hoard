
package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PacketGuiEnergy extends ForestryPacket implements IForestryPacketClient {

    private final int windowId;
    private final int value;

    public PacketGuiEnergy(int windowId, int value) {
        this.windowId = windowId;
        this.value = value;
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.GUI_ENERGY;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeVarInt(windowId);
        data.writeVarInt(value);
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
            int windowId = data.readVarInt();
            int value = data.readVarInt();

            AbstractContainerMenu menu = player.containerMenu;

            if (menu instanceof ContainerTile<?> containerTile
                    && menu.containerId == windowId) {
                containerTile.onGuiEnergy(value);
            }
        }
    }
}
