package buildcraft.lib.gui.json;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class InventorySlotHolder
{
  public final Slot[] slots;

  public InventorySlotHolder(Container container, IInventory inventory) {
    List<Slot> list = new ArrayList<>();
    for (Slot s : container.field_75151_b) {
      if (s.field_75224_c == inventory) {
        list.add(s);
      }
    }
    this.slots = list.<Slot>toArray(new Slot[0]);
  }

  public InventorySlotHolder(Container container, IItemHandler inventory) {
    List<Slot> list = new ArrayList<>();
    for (Slot s : container.field_75151_b) {
      if (s instanceof SlotItemHandler && ((SlotItemHandler)s).getItemHandler() == inventory) {
        list.add(s);
      }
    }
    this.slots = list.<Slot>toArray(new Slot[0]);
  }
}
