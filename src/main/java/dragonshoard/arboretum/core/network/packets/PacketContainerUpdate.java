package dragonshoard.arboretum.core.network.packets;

import dragonshoard.arboretum.core.gui.minecraft.ContainerCraftGUI;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class PacketContainerUpdate extends ForestryPacket
        implements IForestryPacketClient {

    private final int containerId;
    private final CompoundTag data;

    public PacketContainerUpdate(
            AbstractContainerMenu menu,
            CompoundTag data
    ) {
        this.containerId = menu.containerId;
        this.data = data.copy();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.CONTAINER_UPDATE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeVarInt(containerId);
        data.writeNbt(this.data);
    }

    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                Player player
        ) {
            int containerId = data.readVarInt();
            CompoundTag tag = data.readNbt();

            if (tag == null) {
                return;
            }

            AbstractContainerMenu menu = player.containerMenu;

            if (menu.containerId == containerId
                    && menu instanceof ContainerCraftGUI container) {
                container.receiveNBTClient(player, tag);
            }
        }
    }
}