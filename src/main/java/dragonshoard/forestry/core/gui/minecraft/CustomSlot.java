package dragonshoard.forestry.core.gui.minecraft;

import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.IInventorySlots;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;

import javax.annotation.Nullable;

public class CustomSlot extends Slot {

    public CustomSlot(final Container inventory, final int index) {
        super(inventory, index, 0, 0);
    }

    @Override
    public boolean mayPlace(final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        // Machine GUI slots must validate against the actual machine slot.
        // This avoids relying on a Container wrapper to forward validation
        // to the machine component.
        final InventorySlot inventorySlot = this.getInventorySlot();

        if (inventorySlot != null) {
            return !inventorySlot.isReadOnly()
                    && inventorySlot.isValid(stack);
        }

        return this.container.canPlaceItem(this.getSlotIndex(), stack);
    }

    @Nullable
    public InventorySlot getInventorySlot() {
        // TileEntityMachine exposes IInventorySlots directly. Prefer that
        // direct interface before consulting the machine component registry.
        if (this.container instanceof IInventorySlots slots) {
            return slots.getSlot(this.getSlotIndex());
        }

        final IInventorySlots slots =
                Machine.getInterface(IInventorySlots.class, this.container);

        return slots == null ? null : slots.getSlot(this.getSlotIndex());
    }

    public boolean handleClick() {
        final InventorySlot slot = this.getInventorySlot();
        return slot != null && slot.isRecipe();
    }

    public void onSlotClick(
            final ContainerCraftGUI container,
            final int dragType,
            final ClickType clickType,
            final Player player
    ) {
        final ItemStack carried = player.containerMenu.getCarried();

        if (carried.isEmpty() || clickType == ClickType.PICKUP_ALL) {
            this.set(ItemStack.EMPTY);
        } else {
            final ItemStack oneItem = carried.copy();
            oneItem.setCount(1);
            this.set(oneItem);
        }

        this.setChanged();
    }
}