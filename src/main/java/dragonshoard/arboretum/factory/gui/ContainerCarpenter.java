
package dragonshoard.arboretum.factory.gui;

import dragonshoard.arboretum.core.gui.ContainerLiquidTanks;
import dragonshoard.arboretum.core.gui.IContainerCrafting;
import dragonshoard.arboretum.core.gui.slots.SlotCraftMatrix;
import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotLiquidIn;
import dragonshoard.arboretum.core.gui.slots.SlotLocked;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.core.network.packets.PacketItemStackDisplay;
import dragonshoard.arboretum.factory.inventory.InventoryCarpenter;
import dragonshoard.arboretum.factory.tiles.TileCarpenter;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerCarpenter
        extends ContainerLiquidTanks<TileCarpenter>
        implements IContainerCrafting {

    private ItemStack oldCraftPreview = ItemStack.EMPTY;

    public ContainerCarpenter(
            int containerId,
            Inventory playerInventory,
            TileCarpenter tile
    ) {
        super(MenuRegistry.CARPENTER.get(), containerId, tile, playerInventory, 8, 136);

        // Internal inventory
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        tile,
                        InventoryCarpenter.SLOT_INVENTORY_1
                                + column + row * 9,
                        8 + column * 18,
                        90 + row * 18
                ));
            }
        }

        // Liquid input
        addSlot(new SlotLiquidIn(
                tile,
                InventoryCarpenter.SLOT_CAN_INPUT,
                120,
                20
        ));

        // Box input
        addSlot(new SlotFiltered(
                tile,
                InventoryCarpenter.SLOT_BOX,
                83,
                20
        ));

        // Product output
        addSlot(new SlotOutput(
                tile,
                InventoryCarpenter.SLOT_PRODUCT,
                120,
                56
        ));

        // Craft preview
        addSlot(new SlotLocked(
                tile.getCraftPreviewInventory(),
                0,
                80,
                51
        ));

        // Crafting matrix
        Container craftingInventory = tile.getCraftingInventory();

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new SlotCraftMatrix(
                        this,
                        craftingInventory,
                        column + row * 3,
                        10 + column * 18,
                        20 + row * 18
                ));
            }
        }
    }

    @Override
    public void onCraftMatrixChanged(Container inventory, int slot) {
        tile.checkRecipe();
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

    public TileCarpenter getCarpenter() {
        return tile;
    }
}
