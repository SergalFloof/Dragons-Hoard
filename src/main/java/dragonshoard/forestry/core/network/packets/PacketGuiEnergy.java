
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.core.gui.ContainerTile;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;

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

    @SideOnly(Side.CLIENT)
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
