
package dragonshoard.arboretum.core.gui;

import net.minecraft.world.entity.player.Player;
import dragonshoard.arboretum.core.gui.slots.SlotLocked;
import dragonshoard.arboretum.core.inventory.ItemInventory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public abstract class ContainerItemInventory<I extends ItemInventory>
        extends ContainerForestry {

    protected final I inventory;

    protected ContainerItemInventory(
            I inventory,
            Inventory playerInventory,
            int xInv,
            int yInv
    ) {
        this(null, 0, inventory, playerInventory, xInv, yInv);
    }

    protected ContainerItemInventory(
            MenuType<?> menuType,
            int containerId,
            I inventory,
            Inventory playerInventory,
            int xInv,
            int yInv
    ) {
        super(menuType, containerId);
        this.inventory = inventory;
        addPlayerInventory(playerInventory, xInv, yInv);
    }
    @Override
    protected void addHotbarSlot(
            Inventory playerInventory,
            int slot,
            int x,
            int y
    ) {
        ItemStack stackInSlot = playerInventory.getItem(slot);

        if (inventory.isParentItemInventory(stackInSlot)) {
            addSlot(new SlotLocked(playerInventory, slot, x, y));
        } else {
            addSlot(new Slot(playerInventory, slot, x, y));
        }
    }

    @Override
    protected final boolean canAccess(Player player) {
        return inventory.stillValid(player);
    }

    @Override
    public void clicked(
            int slotId,
            int button,
            ClickType clickType,
            Player player
    ) {
        super.clicked(slotId, button, clickType, player);

        if (slotId >= 0 && slotId < slots.size()) {
            inventory.onSlotClick(slots.get(slotId).getSlotIndex(), player);
        }
    }

    public I getItemInventory() {
        return inventory;
    }
}