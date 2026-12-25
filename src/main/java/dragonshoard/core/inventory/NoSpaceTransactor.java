
package dragonshoard.core.inventory;

import javax.annotation.Nullable;

import dragonshoard.api.core.IStackFilter;
import dragonshoard.api.inventory.IItemTransactor;

import net.minecraft.world.item.ItemStack;

public enum NoSpaceTransactor implements IItemTransactor {

    INSTANCE;

    @Override
    public ItemStack insert(
            ItemStack stack,
            boolean allOrNone,
            boolean simulate
    ) {
        return stack;
    }

    @Override
    public ItemStack extract(
            @Nullable IStackFilter filter,
            int min,
            int max,
            boolean simulate
    ) {
        return ItemStack.EMPTY;
    }
}
