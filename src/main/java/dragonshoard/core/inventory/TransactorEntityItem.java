package dragonshoard.core.inventory;



import javax.annotation.Nonnull;

import dragonshoard.api.core.IStackFilter;
import dragonshoard.api.inventory.IItemTransactor;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class TransactorEntityItem implements IItemTransactor.IItemExtractable {

    private final ItemEntity entity;

    public TransactorEntityItem(ItemEntity entity) {
        this.entity = entity;
    }

    @Nonnull
    @Override
    public ItemStack extract(
            IStackFilter filter,
            int min,
            int max,
            boolean simulate
    ) {
        if (entity.isRemoved()) {
            return ItemStack.EMPTY;
        }

        if (min < 1) {
            min = 1;
        }

        if (max < min) {
            return ItemStack.EMPTY;
        }

        ItemStack current = entity.getItem();

        if (current.isEmpty() || current.getCount() < min) {
            return ItemStack.EMPTY;
        }

        if (!filter.matches(current)) {
            return ItemStack.EMPTY;
        }

        ItemStack remaining = current.copy();
        ItemStack extracted = remaining.split(max);

        if (!simulate) {
            if (remaining.isEmpty()) {
                entity.discard();
            } else {
                entity.setItem(remaining);
            }
        }

        return extracted;
    }

    @Override
    public String toString() {
        return entity.toString();
    }
}