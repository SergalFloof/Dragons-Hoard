
package dragonshoard.forestry.core.network.packets;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.circuits.ItemCircuitBoard;
import dragonshoard.forestry.core.gui.IContainerSocketed;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketHandlerServer;
import dragonshoard.forestry.core.network.IForestryPacketServer;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdServer;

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
