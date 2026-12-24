package dragonshoard.core.inventory;

import java.util.ArrayList;
import java.util.List;

import java.util.Arrays;

import javax.annotation.Nonnull;

import dragonshoard.api.core.IStackFilter;
import dragonshoard.api.inventory.IItemTransactor;
import dragonshoard.core.inventory.filter.StackFilter;
import dragonshoard.core.util.StackUtil;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public abstract class AbstractInvItemTransactor implements IItemTransactor {

    @Nonnull
    public static ItemStack asValid(@Nonnull ItemStack stack) {
        return stack.isEmpty() ? ItemStack.EMPTY : stack;
    }

    @Nonnull
    protected abstract ItemStack insert(int slot, @Nonnull ItemStack stack, boolean simulate);

    @Nonnull
    protected abstract ItemStack extract(
            int slot,
            IStackFilter filter,
            int min,
            int max,
            boolean simulate
    );

    protected abstract int getSlots();

    protected abstract boolean isEmpty(int slot);

    @Nonnull
    @Override
    public ItemStack insert(@Nonnull ItemStack stack, boolean allAtOnce, boolean simulate) {
        return allAtOnce
                ? insertAllAtOnce(stack, simulate)
                : insertAnyAmount(stack, simulate);
    }

    @Nonnull
    private ItemStack insertAnyAmount(@Nonnull ItemStack stack, boolean simulate) {
        int slotCount = getSlots();
        List<Integer> emptySlots = new ArrayList<>(slotCount);

        for (int slot = 0; slot < slotCount; slot++) {
            if (isEmpty(slot)) {
                emptySlots.add(slot);
            } else {
                stack = insert(slot, stack, simulate);

                if (stack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
        }

        for (int slot : emptySlots) {
            stack = insert(slot, stack, simulate);

            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }

        return stack;
    }

    @Nonnull
    private ItemStack insertAllAtOnce(@Nonnull ItemStack stack, boolean simulate) {
        ItemStack before = asValid(stack);
        List<Integer> insertedSlots = new ArrayList<>(getSlots());
        List<Integer> emptySlots = new ArrayList<>(getSlots());

        for (int slot = 0; slot < getSlots(); slot++) {
            if (isEmpty(slot)) {
                emptySlots.add(slot);
            } else {
                stack = insert(slot, stack, true);
                insertedSlots.add(slot);

                if (stack.isEmpty()) {
                    break;
                }
            }
        }

        for (int slot : emptySlots) {
            stack = insert(slot, stack, true);
            insertedSlots.add(slot);

            if (stack.isEmpty()) {
                break;
            }
        }

        if (!stack.isEmpty()) {
            return stack;
        }

        if (simulate) {
            return ItemStack.EMPTY;
        }

        for (int slot : insertedSlots) {
            before = insert(slot, before, false);
        }

        if (!before.isEmpty()) {
            throw new IllegalStateException(
                    "Somehow inserting a lot of items at once failed when we thought it shouldn't! ("
                            + getClass() + ")"
            );
        }

        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> insert(NonNullList<ItemStack> stacks, boolean simulate) {
        return stacks;
    }

    @Nonnull
    @Override
    public ItemStack extract(IStackFilter filter, int min, int max, boolean simulate) {
        IStackFilter stackFilter = filter == null ? StackFilter.ALL : filter;

        if (min < 1) {
            min = 1;
        }

        if (min > max || max < 0) {
            return ItemStack.EMPTY;
        }

        int slots = getSlots();
        List<Integer> validSlots = new ArrayList<>();
        int totalSize = 0;
        ItemStack toExtract = ItemStack.EMPTY;

        for (int slot = 0; slot < slots; slot++) {
            ItemStack possible = extract(slot, stackFilter, 1, max - totalSize, true);

            if (!possible.isEmpty()) {
                if (toExtract.isEmpty()) {
                    toExtract = possible.copy();
                }

                if (StackUtil.canMerge(toExtract, possible)) {
                    totalSize += possible.getCount();
                    validSlots.add(slot);

                    if (totalSize >= max) {
                        break;
                    }
                }
            }
        }

        ItemStack total = ItemStack.EMPTY;

        if (min <= totalSize) {
        	for (int slot : validSlots) {
                ItemStack extracted = extract(
                        slot,
                        stackFilter,
                        1,
                        max - total.getCount(),
                        simulate
                );

                if (total.isEmpty()) {
                    total = extracted.copy();
                } else {
                    total.grow(extracted.getCount());
                }
            }
        }

        return total;
    }

    @Override
    public String toString() {
        ItemStack[] stacks = new ItemStack[getSlots()];

        for (int slot = 0; slot < stacks.length; slot++) {
            stacks[slot] = extract(
                    slot,
                    StackFilter.ALL,
                    1,
                    Integer.MAX_VALUE,
                    true
            );
        }

        return Arrays.toString(stacks);
    }
}