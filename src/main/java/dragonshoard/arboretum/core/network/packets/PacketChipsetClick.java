
package dragonshoard.arboretum.core.network.packets;

import dragonshoard.arboretum.core.circuits.ItemCircuitBoard;
import dragonshoard.arboretum.core.gui.IContainerSocketed;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerServer;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class PacketChipsetClick extends ForestryPacket implements IForestryPacketServer {

    private final int slot;

    public PacketChipsetClick(int slot) {
        this.slot = slot;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeVarInt(slot);
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.CHIPSET_CLICK;
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(PacketBufferForestry data, ServerPlayer player) {
            int slot = data.readVarInt();

            AbstractContainerMenu container = player.containerMenu;

            if (container instanceof IContainerSocketed socketed) {
                ItemStack carriedStack = container.getCarried();

                if (carriedStack.getItem() instanceof ItemCircuitBoard) {
                    socketed.handleChipsetClickServer(slot, player, carriedStack);
                }
            }
        }
    }
}
