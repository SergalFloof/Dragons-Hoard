package dragonshoard.forestry.core.utils.datastructures;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class ItemStackSet implements Set<ItemStack> {

    protected final List<ItemStack> itemStacks;

    public ItemStackSet() {
        this.itemStacks = new ArrayList<>();
    }

    @Override
    public String toString() {
        return this.itemStacks.toString();
    }

    protected ItemStack getExisting(final ItemStack stack) {
        for (ItemStack existing : this.itemStacks) {
            if (ItemStack.isSameItemSameTags(existing, stack)) {
                return existing;
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean add(final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        ItemStack existing = this.getExisting(stack);

        if (existing.isEmpty()) {
            return this.itemStacks.add(stack.copy());
        }

        existing.grow(stack.getCount());
        return true;
    }

    @Override
    public boolean addAll(final Collection<? extends ItemStack> collection) {
        boolean changed = false;

        for (ItemStack stack : collection) {
            changed |= this.add(stack);
        }

        return changed;
    }

    @Override
    public void clear() {
        this.itemStacks.clear();
    }

    @Override
    public boolean contains(final Object object) {
        return object instanceof ItemStack stack
                && !this.getExisting(stack).isEmpty();
    }

    @Override
    public boolean containsAll(final Collection<?> collection) {
        for (Object object : collection) {
            if (!this.contains(object)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean isEmpty() {
        return this.itemStacks.isEmpty();
    }

    @Override
    public Iterator<ItemStack> iterator() {
        return this.itemStacks.iterator();
    }

    @Override
    public boolean remove(final Object object) {
        if (!(object instanceof ItemStack stack)) {
            return false;
        }

        ItemStack existing = this.getExisting(stack);

        if (existing.isEmpty()) {
            return false;
        }

        if (existing.getCount() > stack.getCount()) {
            existing.shrink(stack.getCount());
        } else {
            this.itemStacks.remove(existing);
        }

        return true;
    }

    @Override
    public boolean removeAll(final Collection<?> collection) {
        boolean changed = false;

        for (Object object : collection) {
            changed |= this.remove(object);
        }

        return changed;
    }

    @Override
    public boolean retainAll(final Collection<?> collection) {
        return this.itemStacks.retainAll(collection);
    }

    @Override
    public int size() {
        return this.itemStacks.size();
    }

    @Override
    public Object[] toArray() {
        return this.itemStacks.toArray();
    }

    @Override
    public <T> T[] toArray(final T[] array) {
        return this.itemStacks.toArray(array);
    }
}