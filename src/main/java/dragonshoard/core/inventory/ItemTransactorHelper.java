
package dragonshoard.core.inventory;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dragonshoard.api.core.IStackFilter;
import dragonshoard.api.inventory.IItemTransactor;
import dragonshoard.api.pipes.IInjectable;
import dragonshoard.core.util.CapUtil;
import dragonshoard.core.util.StackUtil;

import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.items.IItemHandler;

public final class ItemTransactorHelper {

    private ItemTransactorHelper() {
    }

    @Nonnull
    public static IItemTransactor getTransactor(
            @Nullable ICapabilityProvider provider,
            @Nullable Direction direction
    ) {
        if (provider == null) {
            return NoSpaceTransactor.INSTANCE;
        }

        IItemTransactor transactor = CapUtil.getCapability(
                provider,
                CapUtil.CAP_ITEM_TRANSACTOR,
                direction
        );

        if (transactor != null) {
            return transactor;
        }

        IItemHandler handler = CapUtil.getCapability(
                provider,
                CapUtil.CAP_ITEMS,
                direction
        );

        return handler == null
                ? NoSpaceTransactor.INSTANCE
                : new ItemHandlerWrapper(handler);
    }

    @Nonnull
    public static IItemTransactor getTransactor(
            @Nullable IItemHandler handler
    ) {
        return handler == null
                ? NoSpaceTransactor.INSTANCE
                : new ItemHandlerWrapper(handler);
    }

    @Nonnull
    public static IInjectable getInjectable(
            @Nullable ICapabilityProvider provider,
            @Nullable Direction direction
    ) {
        if (provider == null) {
            return NoSpaceInjectable.INSTANCE;
        }

        IInjectable injectable = CapUtil.getCapability(
                provider,
                dragonshoard.api.pipes.core.PipeApi.CAP_INJECTABLE,
                direction
        );

        return injectable == null
                ? NoSpaceInjectable.INSTANCE
                : injectable;
    }

    @Nonnull
    public static IItemTransactor wrapInjectable(
            @Nullable IInjectable injectable,
            @Nullable Direction direction
    ) {
        return injectable == null
                ? NoSpaceTransactor.INSTANCE
                : new InjectableWrapper(injectable, direction);
    }

    public static NonNullList<ItemStack> insertAllBypass(
            IItemTransactor transactor,
            NonNullList<ItemStack> stacks,
            boolean simulate
    ) {
        NonNullList<ItemStack> leftovers = NonNullList.create();

        for (ItemStack stack : stacks) {
            ItemStack leftover = transactor.insert(stack, false, simulate);

            if (!leftover.isEmpty()) {
                leftovers.add(leftover);
            }
        }

        return leftovers;
    }

    public static int move(
            IItemTransactor source,
            IItemTransactor destination
    ) {
        return move(source, destination, Integer.MAX_VALUE);
    }

    public static int move(
            IItemTransactor source,
            IItemTransactor destination,
            int maxItems
    ) {
        return move(source, destination, null, maxItems);
    }

    public static int move(
            IItemTransactor source,
            IItemTransactor destination,
            @Nullable IStackFilter filter
    ) {
        return move(source, destination, filter, Integer.MAX_VALUE);
    }

    public static int move(
            IItemTransactor source,
            IItemTransactor destination,
            @Nullable IStackFilter filter,
            int maxItems
    ) {
        int moved = 0;

        IStackFilter combined = destination::canPartiallyAccept;

        if (filter != null) {
            combined = combined.and(filter);
        }

        while (moved < maxItems) {
            int amount = moveSingle0(
                    source,
                    destination,
                    combined,
                    maxItems - moved,
                    false,
                    false
            );

            if (amount <= 0) {
                break;
            }

            moved += amount;
        }

        return moved;
    }

    public static int moveSingle(
            IItemTransactor source,
            IItemTransactor destination,
            @Nullable IStackFilter filter,
            boolean simulateSource,
            boolean simulateDestination
    ) {
        return moveSingle(
                source,
                destination,
                filter,
                Integer.MAX_VALUE,
                simulateSource,
                simulateDestination
        );
    }

    public static int moveSingle(
            IItemTransactor source,
            IItemTransactor destination,
            @Nullable IStackFilter filter,
            int maxItems,
            boolean simulateSource,
            boolean simulateDestination
    ) {
        IStackFilter combined = destination::canPartiallyAccept;

        if (filter != null) {
            combined = combined.and(filter);
        }

        return moveSingle0(
                source,
                destination,
                combined,
                maxItems,
                simulateSource,
                simulateDestination
        );
    }

    private static int moveSingle0(
            IItemTransactor source,
            IItemTransactor destination,
            IStackFilter filter,
            int maxItems,
            boolean simulateSource,
            boolean simulateDestination
    ) {
        if (maxItems <= 0) {
            return 0;
        }

        ItemStack potential = source.extract(
                filter,
                1,
                maxItems,
                true
        );

        if (potential.isEmpty()) {
            return 0;
        }

        ItemStack leftover = destination.insert(
                potential,
                false,
                simulateDestination
        );

        int toTake = potential.getCount() - leftover.getCount();

        if (toTake <= 0) {
            return 0;
        }

        IStackFilter exactFilter =
                stack -> StackUtil.canMerge(stack, potential);

        ItemStack taken = source.extract(
                exactFilter,
                toTake,
                toTake,
                simulateSource
        );

        if (taken.getCount() != toTake) {
            throw new IllegalStateException(
                    "A transactor did not respect the simulation flags. "
                            + "Source: " + source.getClass()
                            + ", destination: " + destination.getClass()
                            + ", potential: " + potential
                            + ", leftover: " + leftover
                            + ", extracted: " + taken
                            + ", expected: " + toTake
            );
        }

        return toTake;
    }

    private enum NoSpaceTransactor implements IItemTransactor {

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

    private enum NoSpaceInjectable implements IInjectable {

        INSTANCE;

        @Override
        public boolean canInjectItems(Direction direction) {
            return false;
        }

        @Override
        public ItemStack injectItem(
                ItemStack itemStack,
                boolean doAdd,
                Direction direction,
                net.minecraft.world.item.DyeColor color,
                double speed
        ) {
            return itemStack;
        }
    }

    private static final class InjectableWrapper
            implements IItemTransactor.IItemInsertable {

        private final IInjectable injectable;
        private final Direction direction;

        private InjectableWrapper(
                IInjectable injectable,
                Direction direction
        ) {
            this.injectable = injectable;
            this.direction = direction;
        }

        @Override
        public ItemStack insert(
                ItemStack stack,
                boolean allOrNone,
                boolean simulate
        ) {
            if (stack.isEmpty()
                    || !injectable.canInjectItems(direction)) {
                return stack;
            }

            if (allOrNone) {
                ItemStack simulated = injectable.injectItem(
                        stack.copy(),
                        false,
                        direction,
                        null,
                        0.0
                );

                if (!simulated.isEmpty()) {
                    return stack;
                }
            }

            return injectable.injectItem(
                    stack,
                    !simulate,
                    direction,
                    null,
                    0.0
            );
        }
    }

    private static final class ItemHandlerWrapper
            implements IItemTransactor {

        private final IItemHandler handler;

        private ItemHandlerWrapper(IItemHandler handler) {
            this.handler = handler;
        }

        @Override
        public ItemStack insert(
                ItemStack stack,
                boolean allOrNone,
                boolean simulate
        ) {
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }

            if (allOrNone) {
                ItemStack remaining = stack.copy();

                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    remaining = handler.insertItem(
                            slot,
                            remaining,
                            true
                    );

                    if (remaining.isEmpty()) {
                        break;
                    }
                }

                if (!remaining.isEmpty()) {
                    return stack;
                }
            }

            ItemStack remaining = stack;

            for (int slot = 0; slot < handler.getSlots(); slot++) {
                remaining = handler.insertItem(
                        slot,
                        remaining,
                        simulate
                );

                if (remaining.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }

            return remaining;
        }

        @Override
        public ItemStack extract(
                @Nullable IStackFilter filter,
                int min,
                int max,
                boolean simulate
        ) {
            if (max <= 0 || min > max) {
                return ItemStack.EMPTY;
            }

            ItemStack result = ItemStack.EMPTY;

            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack available = handler.getStackInSlot(slot);

                if (available.isEmpty()) {
                    continue;
                }

                if (filter != null && !filter.matches(available)) {
                    continue;
                }

                if (!result.isEmpty()
                        && !StackUtil.canMerge(result, available)) {
                    continue;
                }

                int remaining = max - result.getCount();

                if (remaining <= 0) {
                    break;
                }

                int amount = Math.min(remaining, available.getCount());

                ItemStack extracted = handler.extractItem(
                        slot,
                        amount,
                        simulate
                );

                if (extracted.isEmpty()) {
                    continue;
                }

                if (result.isEmpty()) {
                    result = extracted.copy();
                } else {
                    result.grow(extracted.getCount());
                }
            }

            return result.getCount() >= min
                    ? result
                    : ItemStack.EMPTY;
        }
    }
}
