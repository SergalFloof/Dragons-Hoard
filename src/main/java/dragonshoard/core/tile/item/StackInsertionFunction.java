package dragonshoard.core.tile.item;


import javax.annotation.Nonnull;

import dragonshoard.core.util.StackUtil;
import net.minecraft.world.item.ItemStack;

@FunctionalInterface
public interface StackInsertionFunction {

    static StackInsertionFunction getInsertionFunction(int maxStackSize) {
        return (slot, addingTo, toInsert) -> {
            if (toInsert.isEmpty()) {
                return new InsertionResult(addingTo, StackUtil.EMPTY);
            }

            if (addingTo.isEmpty()) {
                int maxSize = Math.min(maxStackSize, toInsert.getMaxStackSize());

                if (toInsert.getCount() <= maxSize) {
                    return new InsertionResult(toInsert, StackUtil.EMPTY);
                }

                ItemStack inserted = toInsert.copyWithCount(maxSize);
                ItemStack remainder = toInsert.copy();
                remainder.shrink(maxSize);

                return new InsertionResult(inserted, remainder);
            }

            if (addingTo.getCount() == maxStackSize) {
                return new InsertionResult(addingTo, toInsert);
            }

            if (StackUtil.canMerge(addingTo, toInsert)) {
                ItemStack complete = addingTo.copy();
                int count = addingTo.getCount() + toInsert.getCount();
                int maxSize = Math.min(maxStackSize, complete.getMaxStackSize());

                if (count <= maxSize) {
                    complete.setCount(count);
                    return new InsertionResult(complete, StackUtil.EMPTY);
                }

                complete.setCount(maxSize);

                ItemStack leftOver = toInsert.copy();
                leftOver.setCount(count - maxSize);

                return new InsertionResult(complete, leftOver);
            }

            return new InsertionResult(addingTo, toInsert);
        };
    }

    @Nonnull
    InsertionResult modifyForInsertion(
            int slot,
            @Nonnull ItemStack addingTo,
            @Nonnull ItemStack toInsert
    );

    static StackInsertionFunction getDefaultInserter() {
        return getInsertionFunction(Integer.MAX_VALUE);
    }

    class InsertionResult {
        public static final InsertionResult EMPTY_STACKS =
                new InsertionResult(StackUtil.EMPTY, StackUtil.EMPTY);

        @Nonnull
        public final ItemStack toSet;

        @Nonnull
        public final ItemStack toReturn;

        public InsertionResult(@Nonnull ItemStack toSet, @Nonnull ItemStack toReturn) {
            this.toSet = toSet;
            this.toReturn = toReturn;
        }
    }
}