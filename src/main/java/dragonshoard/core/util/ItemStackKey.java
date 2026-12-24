package dragonshoard.core.util;

import javax.annotation.Nonnull;

import net.minecraft.world.item.ItemStack;

public class ItemStackKey {

    public static final ItemStackKey EMPTY = new ItemStackKey(ItemStack.EMPTY);

    public final @Nonnull ItemStack baseStack;

    private final int hash;

    public ItemStackKey(@Nonnull ItemStack stack) {
        if (stack.isEmpty()) {
            baseStack = ItemStack.EMPTY;
            hash = 0;
        } else {
            this.baseStack = stack.copy();
            this.hash = StackUtil.hash(baseStack);
        }
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null) return false;
        if (obj.getClass() != this.getClass()) return false;

        ItemStackKey other = (ItemStackKey) obj;

        if (hash != other.hash) return false;

        if (baseStack.getItem() != other.baseStack.getItem()) {
            return false;
        }

        return ItemStack.isSameItemSameTags(baseStack, other.baseStack);
    }

    @Override
    public String toString() {
        return "[ItemStackKey " + baseStack + "]";
    }
}