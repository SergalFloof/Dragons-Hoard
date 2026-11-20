
package dragonshoard.forestry.core.network.packets;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import dragonshoard.forestry.core.gui.IGuiActionReceiver;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketHandlerServer;
import dragonshoard.forestry.core.network.IForestryPacketServer;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdServer;

public class PacketGuiAction extends ForestryPacket implements IForestryPacketServer {

    private final int containerId;

    @Nullable
    private final CompoundTag action;

    public PacketGuiAction(AbstractContainerMenu menu, CompoundTag action) {
        this.containerId = menu.containerId;
        this.action = action == null ? null : action.copy();
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.GUI_ACTION;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeVarInt(containerId);
        data.writeNbt(action);
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(PacketBufferForestry data, ServerPlayer player) {
            int containerId = data.readVarInt();
            CompoundTag action = data.readNbt();

            if (action == null) {
                return;
            }

            AbstractContainerMenu menu = player.containerMenu;

            if (menu.containerId == containerId
                    && menu instanceof IGuiActionReceiver receiver) {
                receiver.receiveGuiAction(player, action);
            }
        }
    }
}
