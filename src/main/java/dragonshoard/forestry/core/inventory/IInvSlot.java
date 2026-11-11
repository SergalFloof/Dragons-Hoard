package dragonshoard.forestry.core.inventory;

import net.minecraft.world.item.ItemStack;

/**
 * Represents an abstract inventory slot.
 */
public interface IInvSlot {
    boolean canPutStackInSlot(ItemStack stack);
    boolean canTakeStackFromSlot(ItemStack stack);
    ItemStack decreaseStackInSlot();

    /**
     * The returned stack must not be modified.
     */
    ItemStack getStackInSlot();

    int getIndex();
}