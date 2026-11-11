
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.gui.IContainerSocketed;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketHandlerServer;
import dragonshoard.forestry.core.network.IForestryPacketServer;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdServer;

public class PacketSolderingIronClick extends ForestryPacket implements IForestryPacketServer {

    private final int slot;

    public PacketSolderingIronClick(int slot) {
        this.slot = slot;
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.SOLDERING_IRON_CLICK;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeVarInt(slot);
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(PacketBufferForestry data, ServerPlayer player) throws IOException {
            int slot = data.readVarInt();

            AbstractContainerMenu menu = player.containerMenu;

            if (!(menu instanceof IContainerSocketed socketed)) {
                return;
            }

            ItemStack carriedStack = menu.getCarried();
            socketed.handleSolderingIronClickServer(slot, player, carriedStack);
        }
    }
}
