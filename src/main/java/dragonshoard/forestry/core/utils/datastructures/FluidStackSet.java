package dragonshoard.forestry.core.utils.datastructures;

import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

class FluidStackSet implements Set<FluidStack> {

    protected final List<FluidStack> fluidStacks;

    FluidStackSet() {
        this.fluidStacks = new ArrayList<>();
    }

    @Override
    public String toString() {
        return this.fluidStacks.toString();
    }

    @Nullable
    protected FluidStack getExisting(final FluidStack stack) {
        for (FluidStack existing : this.fluidStacks) {
            if (existing.isFluidEqual(stack)) {
                return existing;
            }
        }
        return null;
    }

    @Override
    public boolean add(final FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }

        FluidStack existing = this.getExisting(stack);

        if (existing == null) {
            return this.fluidStacks.add(stack.copy());
        }

        existing.setAmount(existing.getAmount() + stack.getAmount());
        return true;
    }

    @Override
    public boolean addAll(final Collection<? extends FluidStack> collection) {
        boolean changed = false;

        for (FluidStack stack : collection) {
            changed |= this.add(stack);
        }

        return changed;
    }

    @Override
    public void clear() {
        this.fluidStacks.clear();
    }

    @Override
    public boolean contains(final Object object) {
        return object instanceof FluidStack stack
                && this.getExisting(stack) != null;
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
        return this.fluidStacks.isEmpty();
    }

    @Override
    public Iterator<FluidStack> iterator() {
        return this.fluidStacks.iterator();
    }

    @Override
    public boolean remove(final Object object) {
        if (!(object instanceof FluidStack stack)) {
            return false;
        }

        FluidStack existing = this.getExisting(stack);

        if (existing == null) {
            return false;
        }

        if (existing.getAmount() > stack.getAmount()) {
            existing.setAmount(existing.getAmount() - stack.getAmount());
        } else {
            this.fluidStacks.remove(existing);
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
        return this.fluidStacks.retainAll(collection);
    }

    @Override
    public int size() {
        return this.fluidStacks.size();
    }

    @Override
    public Object[] toArray() {
        return this.fluidStacks.toArray();
    }

    @Override
    public <T> T[] toArray(final T[] array) {
        return this.fluidStacks.toArray(array);
    }
}