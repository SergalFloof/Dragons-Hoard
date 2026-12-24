
package dragonshoard.core.gui.json;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.player.Inventory;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class InventorySlotHolder {

    public final Slot[] slots;

    public InventorySlotHolder(
            AbstractContainerMenu container,
            Inventory inventory
    ) {
        List<Slot> matchingSlots = new ArrayList<>();

        for (Slot slot : container.slots) {
            if (slot.container == inventory) {
                matchingSlots.add(slot);
            }
        }

        this.slots = matchingSlots.toArray(new Slot[0]);
    }

    public InventorySlotHolder(
            AbstractContainerMenu container,
            IItemHandler inventory
    ) {
        List<Slot> matchingSlots = new ArrayList<>();

        for (Slot slot : container.slots) {
            if (slot instanceof SlotItemHandler itemSlot
                    && itemSlot.getItemHandler() == inventory) {
                matchingSlots.add(slot);
            }
        }

        this.slots = matchingSlots.toArray(new Slot[0]);
    }
}
