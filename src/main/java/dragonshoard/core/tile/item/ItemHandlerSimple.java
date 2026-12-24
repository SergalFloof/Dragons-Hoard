
package dragonshoard.core.tile.item;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.jetbrains.annotations.NotNull;

import dragonshoard.api.core.IStackFilter;
import dragonshoard.core.inventory.AbstractInvItemTransactor;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.items.IItemHandlerModifiable;

public class ItemHandlerSimple extends AbstractInvItemTransactor
        implements IItemHandlerModifiable, IItemHandlerAdv,
        INBTSerializable<CompoundTag> {

    private StackInsertionChecker checker;
    private StackInsertionFunction inserter;

    @Nullable
    private StackChangeCallback callback;

    public final NonNullList<ItemStack> stacks;

    public ItemHandlerSimple(int size) {
        this(size, (slot, stack) -> true,
                StackInsertionFunction.getDefaultInserter(), null);
    }

    public ItemHandlerSimple(int size, int maxStackSize) {
        this(size);
        setLimitedInsertor(maxStackSize);
    }

    public ItemHandlerSimple(int size, @Nullable StackChangeCallback callback) {
        this(size, (slot, stack) -> true,
                StackInsertionFunction.getDefaultInserter(), callback);
    }

    public ItemHandlerSimple(
            int size,
            StackInsertionChecker checker,
            StackInsertionFunction insertionFunction,
            @Nullable StackChangeCallback callback
    ) {
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
        this.checker = checker;
        this.inserter = insertionFunction;
        this.callback = callback;
    }

    public void setChecker(StackInsertionChecker checker) {
        this.checker = checker;
    }

    public void setInsertor(StackInsertionFunction insertor) {
        this.inserter = insertor;
    }

    public void setLimitedInsertor(int maxStackSize) {
        setInsertor(StackInsertionFunction.getInsertionFunction(maxStackSize));
    }

    public void setCallback(StackChangeCallback callback) {
        this.callback = callback;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag nbt = new CompoundTag();
        ListTag list = new ListTag();

        for (ItemStack stack : stacks) {
            list.add(stack.save(new CompoundTag()));
        }

        nbt.put("items", list);
        return nbt;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        ListTag list = nbt.getList("items", 10);

        int i;
        for (i = 0; i < list.size() && i < getSlots(); i++) {
            setStackInternal(i, ItemStack.of(list.getCompound(i)));
        }

        for (; i < getSlots(); i++) {
            setStackInternal(i, ItemStack.EMPTY);
        }
    }

    @Override
    public int getSlots() {
        return stacks.size();
    }

    private boolean badSlotIndex(int slot) {
        return slot < 0 || slot >= stacks.size();
    }

    @Override
    protected boolean isEmpty(int slot) {
        return badSlotIndex(slot) || stacks.get(slot).isEmpty();
    }

    @Nonnull
    @Override
    public ItemStack getStackInSlot(int slot) {
        if (badSlotIndex(slot)) {
            return ItemStack.EMPTY;
        }

        return asValid(stacks.get(slot));
    }

    @Nonnull
    @Override
    public ItemStack insertItem(
            int slot,
            @Nonnull ItemStack stack,
            boolean simulate
    ) {
        if (badSlotIndex(slot) || stack.isEmpty()) {
            return stack;
        }

        if (!canSet(slot, stack)) {
            return stack;
        }

        ItemStack current = stacks.get(slot);

        if (!canSet(slot, current)) {
            return stack;
        }

        StackInsertionFunction.InsertionResult result =
                inserter.modifyForInsertion(
                        slot,
                        asValid(current.copy()),
                        asValid(stack.copy())
                );

        if (!canSet(slot, result.toSet)) {
            CrashReport report = CrashReport.forThrowable(
                    new IllegalStateException("Conflicting Insertion!"),
                    "Inserting an item (buildcraft:ItemHandlerSimple)"
            );

            CrashReportCategory category =
                    report.addCategory("Inventory details");

            category.setDetail("Existing Item", () -> current.toString());
            category.setDetail("Inserting Item", stack::toString);
            category.setDetail("To Set", result.toSet::toString);
            category.setDetail("To Return", result.toReturn::toString);
            category.setDetail("Slot", () -> Integer.toString(slot));
            category.setDetail("Checker", () -> checker.getClass().getName());
            category.setDetail("Inserter", () -> inserter.getClass().getName());

            throw new ReportedException(report);
        }

        if (!simulate) {
            setStackInternal(slot, result.toSet);

            if (callback != null) {
                callback.onStackChange(this, slot, current, result.toSet);
            }
        }

        return asValid(result.toReturn);
    }

    @Nonnull
    @Override
    protected ItemStack insert(
            int slot,
            @Nonnull ItemStack stack,
            boolean simulate
    ) {
        return insertItem(slot, stack, simulate);
    }

    @Nonnull
    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (badSlotIndex(slot) || amount <= 0) {
            return ItemStack.EMPTY;
        }

        ItemStack current = stacks.get(slot);

        if (current.isEmpty()) {
            return ItemStack.EMPTY;
        }

        if (current.getCount() < amount) {
            if (simulate) {
                return current.copy();
            }

            setStackInternal(slot, ItemStack.EMPTY);

            if (callback != null) {
                callback.onStackChange(this, slot, current, ItemStack.EMPTY);
            }

            return current;
        }

        ItemStack before = current;
        current = current.copy();

        ItemStack split = current.split(amount);

        if (!simulate) {
            if (current.isEmpty()) {
                current = ItemStack.EMPTY;
            }

            setStackInternal(slot, current);

            if (callback != null) {
                callback.onStackChange(this, slot, before, current);
            }
        }

        return split;
    }

    @Nonnull
    @Override
    protected ItemStack extract(
            int slot,
            IStackFilter filter,
            int min,
            int max,
            boolean simulate
    ) {
        if (badSlotIndex(slot)) {
            return ItemStack.EMPTY;
        }

        if (min <= 0) {
            min = 1;
        }

        if (max < min) {
            return ItemStack.EMPTY;
        }

        ItemStack current = stacks.get(slot);
        ItemStack before = current.copy();

        if (current.getCount() < min || !filter.matches(asValid(current))) {
            return ItemStack.EMPTY;
        }

        if (simulate) {
            ItemStack copy = current.copy();
            return copy.split(max);
        }

        ItemStack split = current.split(max);

        if (current.isEmpty()) {
            stacks.set(slot, ItemStack.EMPTY);
        }

        if (callback != null) {
            callback.onStackChange(this, slot, before, stacks.get(slot));
        }

        return split;
    }

    @Override
    public void setStackInSlot(int slot, @Nonnull ItemStack stack) {
        if (badSlotIndex(slot)) {
            throw new IndexOutOfBoundsException(
                    "Slot index out of range: " + slot
            );
        }

        ItemStack before = stacks.get(slot);
        setStackInternal(slot, stack);

        if (callback != null) {
            callback.onStackChange(this, slot, before, asValid(stack));
        }
    }

    public final boolean canSet(int slot, @Nonnull ItemStack stack) {
        ItemStack copied = asValid(stack);

        if (copied.isEmpty()) {
            return true;
        }

        return checker.canSet(slot, copied);
    }

    private void setStackInternal(int slot, @Nonnull ItemStack stack) {
        stacks.set(slot, asValid(stack));
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }

    @Override
    public String toString() {
        return "ItemHandlerSimple " + stacks;
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return !badSlotIndex(slot) && canSet(slot, stack);
    }
}
