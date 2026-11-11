
package dragonshoard.forestry.factory.gui;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;

import dragonshoard.forestry.registration.MenuRegistry;
import dragonshoard.forestry.core.gui.ContainerSocketed;
import dragonshoard.forestry.core.gui.slots.SlotFiltered;
import dragonshoard.forestry.core.gui.slots.SlotLocked;
import dragonshoard.forestry.core.gui.slots.SlotOutput;
import dragonshoard.forestry.core.network.packets.PacketItemStackDisplay;
import dragonshoard.forestry.factory.tiles.TileCentrifuge;

public class ContainerCentrifuge extends ContainerSocketed<TileCentrifuge> {

    private ItemStack oldCraftPreview = ItemStack.EMPTY;

    public ContainerCentrifuge(
            int containerId,
            Inventory playerInventory,
            TileCentrifuge tile
    ) {
        super(MenuRegistry.CENTRIFUGE.get(), containerId, tile, playerInventory, 8, 84);

        // Resource
        addSlot(new SlotFiltered(tile, 0, 16, 37));

        // Craft preview
        addSlot(new SlotLocked(
                tile.getCraftPreviewInventory(),
                0,
                49,
                37
        ));

        // Product inventory
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new SlotOutput(
                        tile,
                        1 + column + row * 3,
                        112 + column * 18,
                        19 + row * 18
                ));
            }
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        Container craftPreviewInventory = tile.getCraftPreviewInventory();
        ItemStack newCraftPreview = craftPreviewInventory.getItem(0);

        if (!ItemStack.matches(oldCraftPreview, newCraftPreview)) {
            oldCraftPreview = newCraftPreview.copy();

            sendPacketToListeners(
                    new PacketItemStackDisplay(tile, newCraftPreview)
            );
        }
    }
}
