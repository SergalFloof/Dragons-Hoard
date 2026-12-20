
package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.core.gui.IContainerSocketed;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerServer;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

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
