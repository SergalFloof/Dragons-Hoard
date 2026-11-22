package dragonshoard.forestry.core.network.packets;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import dragonshoard.forestry.core.gui.minecraft.ContainerCraftGUI;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;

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