package dragonshoard.api.pipes.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class PipeEventItem extends PipeEvent {

    public final IFlowItems flow;

    protected PipeEventItem(IPipeHolder holder, IFlowItems flow) {
        super(holder);
        this.flow = flow;
    }

    @Deprecated
    protected PipeEventItem(
            boolean canBeCancelled,
            IPipeHolder holder,
            IFlowItems flow
    ) {
        super(canBeCancelled, holder);
        this.flow = flow;
    }

    public static class TryInsert extends PipeEventItem {

        public final DyeColor colour;
        public final Direction from;

        @Nonnull
        public final ItemStack attempting;

        public int accepted;

        public TryInsert(
                IPipeHolder holder,
                IFlowItems flow,
                DyeColor colour,
                Direction from,
                @Nonnull ItemStack attempting
        ) {
            super(true, holder, flow);
            this.colour = colour;
            this.from = from;
            this.attempting = attempting;
            this.accepted = attempting.getCount();
        }

        @Override
        public void cancel() {
            super.cancel();
        }
    }

    public static abstract class ReachDest extends PipeEventItem {

        public DyeColor colour;

        @Nonnull
        private ItemStack stack;

        public ReachDest(
                IPipeHolder holder,
                IFlowItems flow,
                DyeColor colour,
                @Nonnull ItemStack stack
        ) {
            super(holder, flow);
            this.colour = colour;
            this.stack = stack;
        }

        @Nonnull
        public ItemStack getStack() {
            return stack;
        }

        public void setStack(ItemStack stack) {
            this.stack = Objects.requireNonNull(stack, "stack");
        }
    }

    public static class OnInsert extends ReachDest {

        public final Direction from;

        public OnInsert(
                IPipeHolder holder,
                IFlowItems flow,
                DyeColor colour,
                @Nonnull ItemStack stack,
                Direction from
        ) {
            super(holder, flow, colour, stack);
            this.from = from;
        }
    }

    public static class ReachCenter extends ReachDest {

        public final Direction from;

        public ReachCenter(
                IPipeHolder holder,
                IFlowItems flow,
                DyeColor colour,
                @Nonnull ItemStack stack,
                Direction from
        ) {
            super(holder, flow, colour, stack);
            this.from = from;
        }
    }

    public static class ReachEnd extends ReachDest {

        public final Direction to;

        public ReachEnd(
                IPipeHolder holder,
                IFlowItems flow,
                DyeColor colour,
                @Nonnull ItemStack stack,
                Direction to
        ) {
            super(holder, flow, colour, stack);
            this.to = to;
        }
    }

    public static abstract class Ejected extends PipeEventItem {

        public final ItemStack inserted;

        @Nonnull
        private ItemStack excess;

        public final Direction to;

        protected Ejected(
                IPipeHolder holder,
                IFlowItems flow,
                ItemStack inserted,
                ItemStack excess,
                Direction to
        ) {
            super(holder, flow);
            this.inserted = inserted;
            this.excess = excess;
            this.to = to;
        }

        @Nonnull
        public ItemStack getExcess() {
            return excess;
        }

        public void setExcess(ItemStack stack) {
            this.excess = Objects.requireNonNull(stack, "stack");
        }

        public static class IntoPipe extends Ejected {

            public final IFlowItems otherPipe;

            public IntoPipe(
                    IPipeHolder holder,
                    IFlowItems flow,
                    ItemStack inserted,
                    ItemStack excess,
                    Direction to,
                    IFlowItems otherPipe
            ) {
                super(holder, flow, inserted, excess, to);
                this.otherPipe = otherPipe;
            }
        }

        public static class IntoTile extends Ejected {

            public final BlockEntity tile;

            public IntoTile(
                    IPipeHolder holder,
                    IFlowItems flow,
                    ItemStack inserted,
                    ItemStack excess,
                    Direction to,
                    BlockEntity tile
            ) {
                super(holder, flow, inserted, excess, to);
                this.tile = tile;
            }
        }
    }

    public static class SideCheck extends PipeEventItem {

        public final DyeColor colour;
        public final Direction from;

        @Nonnull
        public final ItemStack stack;

        private final int[] priority = new int[6];

        private final EnumSet<Direction> allowed =
                EnumSet.allOf(Direction.class);

        public SideCheck(
                IPipeHolder holder,
                IFlowItems flow,
                DyeColor colour,
                Direction from,
                @Nonnull ItemStack stack
        ) {
            super(holder, flow);
            this.colour = colour;
            this.from = from;
            this.stack = stack;
        }

        public boolean isAllowed(Direction side) {
            return allowed.contains(side);
        }

        public void disallow(Direction... sides) {
            for (Direction side : sides) {
                allowed.remove(side);
            }
        }

        public void disallowAll(Collection<Direction> sides) {
            allowed.removeAll(sides);
        }

        public void disallowAllExcept(Direction... sides) {
            allowed.retainAll(Arrays.asList(sides));
        }

        public void disallowAll() {
            allowed.clear();
        }

        public void increasePriority(Direction side) {
            increasePriority(side, 1);
        }

        public void increasePriority(Direction side, int by) {
            priority[side.ordinal()] -= by;
        }

        public void decreasePriority(Direction side) {
            decreasePriority(side, 1);
        }

        public void decreasePriority(Direction side, int by) {
            increasePriority(side, -by);
        }

        public List<EnumSet<Direction>> getOrder() {
            if (allowed.isEmpty()) {
                return ImmutableList.of();
            }

            if (allowed.size() == 1) {
                return ImmutableList.of(allowed);
            }

            int firstPriority = priority[0];

            boolean hasDifferentPriorities = false;

            for (int i = 1; i < priority.length; i++) {
                if (priority[i] != firstPriority) {
                    hasDifferentPriorities = true;
                    break;
                }
            }

            if (!hasDifferentPriorities) {
                return ImmutableList.of(allowed);
            }

            int[] ordered = Arrays.copyOf(priority, priority.length);
            Arrays.sort(ordered);

            List<EnumSet<Direction>> result = new ArrayList<>();

            int lastPriority = Integer.MIN_VALUE;

            for (int currentPriority : ordered) {
                if (currentPriority == lastPriority) {
                    continue;
                }

                lastPriority = currentPriority;

                EnumSet<Direction> set =
                        EnumSet.noneOf(Direction.class);

                for (Direction direction : Direction.values()) {
                    if (allowed.contains(direction)
                            && priority[direction.ordinal()] == currentPriority) {
                        set.add(direction);
                    }
                }

                if (!set.isEmpty()) {
                    result.add(set);
                }
            }

            return result;
        }
    }

    public static class TryBounce extends PipeEventItem {

        public final DyeColor colour;
        public final Direction from;

        @Nonnull
        public final ItemStack stack;

        public boolean canBounce = false;

        public TryBounce(
                IPipeHolder holder,
                IFlowItems flow,
                DyeColor colour,
                Direction from,
                @Nonnull ItemStack stack
        ) {
            super(holder, flow);
            this.colour = colour;
            this.from = from;
            this.stack = stack;
        }
    }

    public static class Drop extends PipeEventItem {

        private final ItemEntity entity;

        public Drop(
                IPipeHolder holder,
                IFlowItems flow,
                ItemEntity entity
        ) {
            super(holder, flow);
            this.entity = entity;
        }

        @Nonnull
        public ItemStack getStack() {
            ItemStack item = entity.getItem();
            return item.isEmpty() ? ItemStack.EMPTY : item;
        }

        public void setStack(ItemStack stack) {
            Objects.requireNonNull(stack, "stack");
            entity.setItem(stack.isEmpty() ? ItemStack.EMPTY : stack);
        }

        public ItemEntity getEntity() {
            return entity;
        }
    }

    public static abstract class OrderedEvent extends PipeEventItem {

        public final List<EnumSet<Direction>> orderedDestinations;

        public OrderedEvent(
                IPipeHolder holder,
                IFlowItems flow,
                List<EnumSet<Direction>> orderedDestinations
        ) {
            super(holder, flow);
            this.orderedDestinations = orderedDestinations;
        }

        public EnumSet<Direction> getAllPossibleDestinations() {
            EnumSet<Direction> result =
                    EnumSet.noneOf(Direction.class);

            for (EnumSet<Direction> directions : orderedDestinations) {
                result.addAll(directions);
            }

            return result;
        }

        public ImmutableList<Direction> generateRandomOrder() {
            ImmutableList.Builder<Direction> builder =
                    ImmutableList.builder();

            for (EnumSet<Direction> directions : orderedDestinations) {
                List<Direction> shuffled = new ArrayList<>(directions);
                Collections.shuffle(shuffled);
                builder.addAll(shuffled);
            }

            return builder.build();
        }
    }

    public static class Split extends OrderedEvent {

        public final List<ItemEntry> items = new ArrayList<>();

        public Split(
                IPipeHolder holder,
                IFlowItems flow,
                List<EnumSet<Direction>> order,
                ItemEntry toSplit
        ) {
            super(holder, flow, order);
            items.add(toSplit);
        }
    }

    public static class FindDest extends OrderedEvent {

        public final ImmutableList<ItemEntry> items;

        public FindDest(
                IPipeHolder holder,
                IFlowItems flow,
                List<EnumSet<Direction>> orderedDestinations,
                ImmutableList<ItemEntry> items
        ) {
            super(holder, flow, orderedDestinations);
            this.items = items;
        }
    }

    public static class ModifySpeed extends PipeEventItem {

        public final ItemEntry item;

        public final double currentSpeed;

        public double targetSpeed = 0.0D;
        public double maxSpeedChange = 0.0D;

        public ModifySpeed(
                IPipeHolder holder,
                IFlowItems flow,
                ItemEntry item,
                double initSpeed
        ) {
            super(holder, flow);
            this.item = item;
            this.currentSpeed = initSpeed;
        }

        public void modifyTo(double target, double maxDelta) {
            this.targetSpeed = target;
            this.maxSpeedChange = maxDelta;
        }
    }

    public static class ItemEntry {

        public final DyeColor colour;

        @Nonnull
        public final ItemStack stack;

        public final Direction from;

        @Nullable
        public List<Direction> to;

        public ItemEntry(
                DyeColor colour,
                @Nonnull ItemStack stack,
                Direction from
        ) {
            this.colour = colour;
            this.stack = stack;
            this.from = from;
        }
    }
}