
package dragonshoard.forestry.core.inventory.wrappers;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public class InventoryMapper extends InvWrapperBase {

    private final Container inv;
    private final int start;
    private final int size;
    private int stackSizeLimit = -1;

    public InventoryMapper(Container inv) {
        this(inv, 0, inv.getContainerSize(), true);
    }

    public InventoryMapper(Container inv, boolean checkItems) {
        this(inv, 0, inv.getContainerSize(), checkItems);
    }

    /**
     * Creates a view of a range of an existing inventory.
     *
     * @param inv   The backing inventory.
     * @param start The first slot in the backing inventory.
     * @param size  The number of slots exposed by this wrapper.
     */
    public InventoryMapper(Container inv, int start, int size) {
        this(inv, start, size, true);
    }

    public InventoryMapper(Container inv, int start, int size, boolean checkItems) {
        super(inv, checkItems);

        if (start < 0 || size < 0 || start > inv.getContainerSize() - size) {
            throw new IndexOutOfBoundsException(
                "Invalid inventory range: start=" + start
                    + ", size=" + size
                    + ", inventorySize=" + inv.getContainerSize()
            );
        }

        this.inv = inv;
        this.start = start;
        this.size = size;
    }

    private int mapSlot(int slot) {
        if (slot < 0 || slot >= size) {
            throw new IndexOutOfBoundsException(
                "Slot " + slot + " outside mapped inventory size " + size
            );
        }

        return start + slot;
    }

    @Override
    public boolean isEmpty() {
        for (int slot = 0; slot < size; slot++) {
            if (!inv.getItem(start + slot).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public int getContainerSize() {
        return size;
    }

    @Override
    public ItemStack getItem(int slot) {
        return inv.getItem(mapSlot(slot));
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return inv.removeItem(mapSlot(slot), amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return inv.removeItemNoUpdate(mapSlot(slot));
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        inv.setItem(mapSlot(slot), stack);
    }

    @Override
    public int getMaxStackSize() {
        return stackSizeLimit > 0
            ? stackSizeLimit
            : inv.getMaxStackSize();
    }

    public void setStackSizeLimit(int limit) {
        stackSizeLimit = limit;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !checkItems() || inv.canPlaceItem(mapSlot(slot), stack);
    }

    @Override
    public void setChanged() {
        inv.setChanged();
    }
}
