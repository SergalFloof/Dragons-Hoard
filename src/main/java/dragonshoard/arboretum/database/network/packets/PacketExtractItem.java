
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
import net.minecraftforge.items.wrapper.InvWrapper;

public class PacketExtractItem extends ForestryPacket
        implements IForestryPacketServer {

    public static final int HALF = 1;
    public static final int SHIFT = 2;
    public static final int CLONE = 4;

    private final int invIndex;
    private final byte flags;

    public PacketExtractItem(int invIndex, byte flags) {
        this.invIndex = invIndex;
        this.flags = flags;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeInt(invIndex);
        data.writeByte(flags);
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.EXTRACT_ITEM;
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                ServerPlayer player
        ) {
            int invIndex = data.readInt();
            byte flags = data.readByte();

            AbstractContainerMenu container = player.containerMenu;

            // Do not extract while the player is carrying an item.
            if (!container.getCarried().isEmpty()) {
                return;
            }

            if (!(container instanceof ContainerDatabase databaseContainer)) {
                return;
            }

            IItemHandler itemHandler = databaseContainer.getItemHandler();

            if (itemHandler == null
                    || invIndex < 0
                    || invIndex >= itemHandler.getSlots()) {
                return;
            }

            // Get the item in the requested database slot.
            ItemStack itemStack =
                    itemHandler.extractItem(invIndex, 64, true);

            if (itemStack.isEmpty()) {
                return;
            }

            int maxItemCount = itemStack.getMaxStackSize();
            int itemCount = itemStack.getCount();

            // Clone the item without removing it from the database.
            if ((flags & CLONE) == CLONE) {
                ItemStack extracted = itemStack.copy();
                extracted.setCount(maxItemCount);

                container.setCarried(extracted);
                container.broadcastChanges();
                return;
            }

            int count = 64;

            if ((flags & HALF) == HALF && itemCount > 1) {
                count = itemCount / 2;
            }

            count = Math.min(count, maxItemCount);

            // Simulate extraction before changing either inventory.
            ItemStack extracted =
                    itemHandler.extractItem(invIndex, count, true);

            if (extracted.isEmpty()) {
                return;
            }

            if ((flags & SHIFT) == SHIFT) {
                IItemHandler playerInventory =
                        new InvWrapper(player.getInventory());

                // Only extract if the entire stack can fit.
                ItemStack remaining = ItemHandlerHelper.insertItem(
                        playerInventory,
                        extracted,
                        true
                );

                if (remaining.isEmpty()) {
                    extracted = itemHandler.extractItem(
                            invIndex,
                            count,
                            false
                    );

                    ItemHandlerHelper.insertItem(
                            playerInventory,
                            extracted,
                            false
                    );
                }
            } else {
                // Extract directly into the player's carried stack.
                extracted = itemHandler.extractItem(
                        invIndex,
                        count,
                        false
                );

                container.setCarried(extracted);
            }

            container.broadcastChanges();
        }
    }
}
