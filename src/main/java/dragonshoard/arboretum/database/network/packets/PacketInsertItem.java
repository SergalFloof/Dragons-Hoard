
package dragonshoard.arboretum.database.network.packets;

import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerServer;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdServer;
import dragonshoard.arboretum.database.gui.ContainerDatabase;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class PacketInsertItem extends ForestryPacket
        implements IForestryPacketServer {

    private final boolean single;

    public PacketInsertItem(boolean single) {
        this.single = single;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBoolean(single);
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.INSERT_ITEM;
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                ServerPlayer player
        ) {
            boolean single = data.readBoolean();

            AbstractContainerMenu container = player.containerMenu;

            if (!(container instanceof ContainerDatabase databaseContainer)) {
                return;
            }

            IItemHandler itemHandler = databaseContainer.getItemHandler();

            if (itemHandler == null) {
                return;
            }

            ItemStack playerStack = container.getCarried();

            if (playerStack.isEmpty()) {
                return;
            }

            ItemStack itemStack = playerStack.copy();

            if (single) {
                itemStack.setCount(1);
            }

            ItemStack remaining = ItemHandlerHelper.insertItemStacked(
                    itemHandler,
                    itemStack,
                    false
            );

            if (single && remaining.isEmpty()) {
                // One item was successfully inserted.
                playerStack.shrink(1);

                container.setCarried(
                        playerStack.isEmpty() ? ItemStack.EMPTY : playerStack
                );
            } else {
                // Keep whatever could not be inserted in the carried stack.
                container.setCarried(remaining);
            }

            container.broadcastChanges();
        }
    }
}
