package dragonshoard.forestry.core.inventory;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

/**
 * Adapts a single IItemHandler slot to IInvSlot.
 */
public class InvSlot implements IInvSlot {
    private final IItemHandler inventory;
    protected final int slot;

    public InvSlot(IItemHandler inventory, int slot) {
        this.inventory = inventory;
        this.slot = slot;
    }

    @Override
    public int getIndex() {
        return slot;
    }

    @Override
    public boolean canPutStackInSlot(ItemStack stack) {
        ItemStack remainder = inventory.insertItem(slot, stack, true);
        return remainder.isEmpty() || remainder.getCount() < stack.getCount();
    }

    @Override
    public boolean canTakeStackFromSlot(ItemStack stack) {
        return !inventory.extractItem(slot, 1, true).isEmpty();
    }

    @Override
    public ItemStack decreaseStackInSlot() {
        return inventory.extractItem(slot, 1, false);
    }

    @Override
    public ItemStack getStackInSlot() {
        return inventory.getStackInSlot(slot);
    }
}