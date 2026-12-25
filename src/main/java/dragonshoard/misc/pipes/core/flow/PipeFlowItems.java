
package dragonshoard.misc.pipes.core.flow;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;

import dragonshoard.api.core.IStackFilter;
import dragonshoard.api.inventory.IItemTransactor;
import dragonshoard.api.pipes.IInjectable;
import dragonshoard.api.pipes.core.IFlowItems;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipe.ConnectedType;
import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeEventItem;
import dragonshoard.api.pipes.core.PipeFlow;
import dragonshoard.core.inventory.ItemTransactorHelper;
import dragonshoard.core.inventory.NoSpaceTransactor;
import dragonshoard.core.util.CapUtil;
import dragonshoard.core.util.data.DelayedList;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourStone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.LogicalSide;

public final class PipeFlowItems extends PipeFlow implements IFlowItems {

    private static final double EXTRACT_SPEED = 0.08;

    public static final int NET_CREATE_ITEM = 2;

    private final DelayedList<TravellingItem> items = new DelayedList<>();
    private final List<ItemStack> postDropCache = new ArrayList<>();

    public PipeFlowItems(IPipe pipe) {
        super(pipe);
    }

    public PipeFlowItems(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);

        ListTag list = nbt.getList("items", CompoundTag.TAG_COMPOUND);
        long tickNow = pipe.getHolder().getPipeWorld().getGameTime();

        for (int i = 0; i < list.size(); i++) {
            TravellingItem item = new TravellingItem(list.getCompound(i), tickNow);

            if (!item.stack.isEmpty()) {
                items.add(item.getCurrentDelay(tickNow), item);
            }
        }
    }

    @Override
    public CompoundTag writeToNbt() {
        CompoundTag nbt = super.writeToNbt();
        ListTag list = new ListTag();

        long tickNow = pipe.getHolder().getPipeWorld().getGameTime();

        for (List<TravellingItem> delayed : items.getAllElements()) {
            for (TravellingItem item : delayed) {
                list.add(item.writeToNbt(tickNow));
            }
        }

        nbt.put("items", list);
        return nbt;
    }

    // Networking

    @Override
    public void readPayload(
            int id,
            net.minecraft.network.FriendlyByteBuf buffer,
            LogicalSide side
    ) throws IOException {
        if (side != LogicalSide.CLIENT || id != NET_CREATE_ITEM) {
            return;
        }

        ItemStack stack = buffer.readItem();
        boolean toCenter = buffer.readBoolean();
        Direction direction = Direction.from3DDataValue(buffer.readUnsignedByte());

        int colourId = buffer.readByte();
        DyeColor colour = colourId < 0 ? null : DyeColor.byId(colourId);

        int timeToDest = buffer.readVarInt();

        if (stack.isEmpty() || direction == null) {
            return;
        }

        TravellingItem item = new TravellingItem(stack);
        item.toCenter = toCenter;
        item.side = direction;
        item.colour = colour;
        item.timeToDest = Math.max(0, timeToDest);
        item.tickStarted = pipe.getHolder().getPipeWorld().getGameTime() + 1;
        item.tickFinished = item.tickStarted + item.timeToDest;

        items.add(item.timeToDest + 1, item);
    }

    private void sendItemDataToClient(TravellingItem item) {
        Level world = pipe.getHolder().getPipeWorld();

        if (world.isClientSide || item.stack.isEmpty() || item.side == null) {
            return;
        }

        sendCustomPayload(NET_CREATE_ITEM, buffer -> {
            buffer.writeItem(item.stack.copy());
            buffer.writeBoolean(item.toCenter);
            buffer.writeByte(item.side.get3DDataValue());
            buffer.writeByte(item.colour == null ? -1 : item.colour.getId());
            buffer.writeVarInt(item.timeToDest);
        });
    }

    @Override
    public void addDrops(NonNullList<ItemStack> toDrop, int fortune) {
        super.addDrops(toDrop, fortune);

        for (List<TravellingItem> delayed : items.getAllElements()) {
            for (TravellingItem item : delayed) {
                if (!item.isPhantom && !item.stack.isEmpty()) {
                    toDrop.add(item.stack);
                }
            }
        }
    }

    // IFlowItems

    @Override
    public int tryExtractItems(
            int count,
            Direction from,
            @Nullable DyeColor colour,
            IStackFilter filter,
            boolean simulate
    ) {
        Level world = pipe.getHolder().getPipeWorld();

        if (world.isClientSide) {
            throw new IllegalStateException("Cannot extract items on the client side!");
        }

        if (from == null || count <= 0) {
            return 0;
        }

        BlockEntity tile = pipe.getConnectedTile(from);
        IItemTransactor transactor = ItemTransactorHelper.getTransactor(
                tile,
                from.getOpposite()
        );

        ItemStack possible = transactor.extract(filter, 1, count, true);

        if (possible.isEmpty()) {
            return 0;
        }

        if (possible.getCount() > possible.getMaxStackSize()) {
            possible.setCount(possible.getMaxStackSize());
            count = possible.getMaxStackSize();
        }

        IPipeHolder holder = pipe.getHolder();

        PipeEventItem.TryInsert tryInsert = new PipeEventItem.TryInsert(
                holder,
                this,
                colour,
                from,
                possible
        );

        holder.fireEvent(tryInsert);

        if (tryInsert.isCanceled() || tryInsert.accepted <= 0) {
            return 0;
        }

        count = Math.min(count, tryInsert.accepted);

        ItemStack extracted = transactor.extract(
                filter,
                count,
                count,
                simulate
        );

        if (extracted.isEmpty()) {
            throw new IllegalStateException(
                    "The transactor " + transactor
                            + " returned an empty item stack from a known good request!"
            );
        }

        if (!simulate) {
            insertItemEvents(extracted, colour, EXTRACT_SPEED, from);
        }

        return extracted.getCount();
    }

    @Override
    public void sendPhantomItem(
            @Nonnull ItemStack stack,
            @Nullable Direction from,
            @Nullable Direction to,
            @Nullable DyeColor colour
    ) {
        if (from == null && to == null) {
            return;
        }

        boolean twoItems = from != null && to != null;

        Direction firstSide = from == null ? to : from;

        long now = pipe.getHolder().getPipeWorld().getGameTime();

        TravellingItem firstItem = new TravellingItem(stack.copy());
        firstItem.isPhantom = true;
        firstItem.toCenter = from != null;
        firstItem.colour = colour;
        firstItem.side = firstSide;
        firstItem.speed = EXTRACT_SPEED;
        firstItem.genTimings(now, getPipeLength(firstItem.side));

        items.add(firstItem.timeToDest, firstItem);
        sendItemDataToClient(firstItem);

        if (twoItems) {
            TravellingItem secondItem = new TravellingItem(stack.copy());
            secondItem.isPhantom = true;
            secondItem.toCenter = false;
            secondItem.colour = colour;
            secondItem.side = to;
            secondItem.speed = EXTRACT_SPEED;
            secondItem.genTimings(
                    firstItem.tickFinished,
                    getPipeLength(secondItem.side)
            );

            items.add(secondItem.timeToDest, secondItem);
            sendItemDataToClient(secondItem);
        }
    }

    // PipeFlow


    @SuppressWarnings("unchecked")
    @Override
    public <T> LazyOptional<T> getCapability(
            @Nonnull Capability<T> capability,
            @Nullable Direction facing
    ) {
        if (capability == PipeApi.CAP_INJECTABLE) {
            return LazyOptional.of(() -> (T) this);
        }

        if (capability == CapUtil.CAP_ITEM_TRANSACTOR) {
            return LazyOptional.of(() ->
                    (T) ItemTransactorHelper.wrapInjectable(this, facing)
            );
        }

        return super.getCapability(capability, facing);
    }


    @Override
    public boolean canConnect(Direction face, PipeFlow other) {
        return other instanceof IFlowItems;
    }

    @Override
    public boolean canConnect(Direction face, BlockEntity otherTile) {
        return ItemTransactorHelper.getTransactor(
                otherTile,
                face.getOpposite()
        ) != NoSpaceTransactor.INSTANCE;
    }

    @Override
    public void onTick() {
        Level world = pipe.getHolder().getPipeWorld();

        List<TravellingItem> toTick = items.advance();
        long currentTime = world.getGameTime();

        for (TravellingItem item : toTick) {
            if (item.tickFinished > currentTime) {
                items.add(
                        (int) (item.tickFinished - currentTime),
                        item
                );
                continue;
            }

            if (item.isPhantom) {
                postDropCache.add(item.stack);
                continue;
            }

            if (world.isClientSide) {
                continue;
            }

            if (item.toCenter) {
                onItemReachCenter(item);
            } else {
                onItemReachEnd(item);
            }
        }
    }

    @Override
    public void postPluggableTick() {
        postDropCache.clear();
    }

    private void onItemReachCenter(TravellingItem item) {
        IPipeHolder holder = pipe.getHolder();

        PipeEventItem.ReachCenter reachCenter = new PipeEventItem.ReachCenter(
                holder,
                this,
                item.colour,
                item.stack,
                item.side
        );

        holder.fireEvent(reachCenter);

        if (reachCenter.getStack().isEmpty()) {
            return;
        }

        PipeEventItem.SideCheck sideCheck = new PipeEventItem.SideCheck(
                holder,
                this,
                reachCenter.colour,
                reachCenter.from,
                reachCenter.getStack()
        );

        sideCheck.disallow(reachCenter.from);

        for (Direction direction : Direction.values()) {
            if (item.tried.contains(direction) || !pipe.isConnected(direction)) {
                sideCheck.disallow(direction);
            }
        }

        holder.fireEvent(sideCheck);

        List<EnumSet<Direction>> order = sideCheck.getOrder();

        if (order.isEmpty()) {
            PipeEventItem.TryBounce tryBounce = new PipeEventItem.TryBounce(
                    holder,
                    this,
                    reachCenter.colour,
                    reachCenter.from,
                    reachCenter.getStack()
            );

            holder.fireEvent(tryBounce);

            if (tryBounce.canBounce) {
                order = ImmutableList.of(EnumSet.of(reachCenter.from));
            } else {
                dropItem(
                        item.stack,
                        item.side.getOpposite(),
                        item.speed
                );
                return;
            }
        }

        PipeEventItem.ItemEntry entry = new PipeEventItem.ItemEntry(
                reachCenter.colour,
                reachCenter.getStack(),
                reachCenter.from
        );

        PipeEventItem.Split split = new PipeEventItem.Split(
                holder,
                this,
                order,
                entry
        );

        holder.fireEvent(split);

        ImmutableList<PipeEventItem.ItemEntry> entries =
                ImmutableList.copyOf(split.items);

        PipeEventItem.FindDest findDest = new PipeEventItem.FindDest(
                holder,
                this,
                order,
                entries
        );

        holder.fireEvent(findDest);

        long now = holder.getPipeWorld().getGameTime();

        for (PipeEventItem.ItemEntry itemEntry : findDest.items) {
            if (itemEntry.stack.isEmpty()) {
                continue;
            }

            PipeEventItem.ModifySpeed modifySpeed =
                    new PipeEventItem.ModifySpeed(
                            holder,
                            this,
                            itemEntry,
                            item.speed
                    );

            final double newSpeed;

            if (holder.fireEvent(modifySpeed)) {
                double target = modifySpeed.targetSpeed;
                double maxDelta = modifySpeed.maxSpeedChange;

                if (item.speed < target) {
                    newSpeed = Math.min(target, item.speed + maxDelta);
                } else if (item.speed > target) {
                    newSpeed = Math.max(target, item.speed - maxDelta);
                } else {
                    newSpeed = item.speed;
                }
            } else {
                newSpeed = item.speed > 0.03
                        ? Math.max(
                                0.03,
                                item.speed - PipeBehaviourStone.SPEED_DELTA
                        )
                        : item.speed;
            }

            List<Direction> destinations = itemEntry.to;

            if (destinations == null || destinations.isEmpty()) {
                destinations = findDest.generateRandomOrder();
            }

            if (destinations.isEmpty()) {
                dropItem(
                        itemEntry.stack,
                        item.side.getOpposite(),
                        newSpeed
                );
            } else {
                TravellingItem newItem = new TravellingItem(
                        itemEntry.stack.copy()
                );

                newItem.tried.addAll(item.tried);
                newItem.toCenter = false;
                newItem.colour = itemEntry.colour;
                newItem.side = destinations.get(0);
                newItem.speed = newSpeed;
                newItem.genTimings(now, getPipeLength(newItem.side));

                items.add(newItem.timeToDest, newItem);
                sendItemDataToClient(newItem);
            }
        }
    }

    private void onItemReachEnd(TravellingItem item) {
        IPipeHolder holder = pipe.getHolder();

        PipeEventItem.ReachEnd reachEnd = new PipeEventItem.ReachEnd(
                holder,
                this,
                item.colour,
                item.stack,
                item.side
        );

        holder.fireEvent(reachEnd);

        item.colour = reachEnd.colour;
        item.stack = reachEnd.getStack();

        ItemStack excess = item.stack;

        if (excess.isEmpty()) {
            return;
        }

        if (pipe.isConnected(item.side)) {
            ConnectedType type = pipe.getConnectedType(item.side);
            Direction oppositeSide = item.side.getOpposite();

            switch (type) {
                case PIPE: {
                    IPipe otherPipe = pipe.getConnectedPipe(item.side);

                    if (otherPipe == null) {
                        break;
                    }

                    PipeFlow otherFlow = otherPipe.getFlow();

                    if (otherFlow instanceof IFlowItems flowItems) {
                        ItemStack before = excess;

                        excess = flowItems.injectItem(
                                excess.copy(),
                                true,
                                oppositeSide,
                                item.colour,
                                item.speed
                        );

                        if (!excess.isEmpty()) {
                            before = before.copy();
                            before.shrink(excess.getCount());
                        }

                        excess = fireEventEjectIntoPipe(
                                flowItems,
                                item.side,
                                before,
                                excess
                        );
                    }

                    break;
                }

                case TILE: {
                    BlockEntity tile = pipe.getConnectedTile(item.side);

                    IInjectable injectable =
                            ItemTransactorHelper.getInjectable(
                                    tile,
                                    oppositeSide
                            );

                    ItemStack before = excess;

                    excess = injectable.injectItem(
                            excess.copy(),
                            true,
                            oppositeSide,
                            item.colour,
                            item.speed
                    );

                    if (!excess.isEmpty()) {
                        IItemTransactor transactor =
                                ItemTransactorHelper.getTransactor(
                                        tile,
                                        oppositeSide
                                );

                        excess = transactor.insert(
                                excess,
                                false,
                                false
                        );
                    }

                    excess = fireEventEjectIntoTile(
                            tile,
                            item.side,
                            before,
                            excess
                    );

                    break;
                }
            }
        }

        if (excess.isEmpty()) {
            postDropCache.add(item.stack);
            return;
        }

        item.tried.add(item.side);
        item.toCenter = true;
        item.stack = excess;
        item.genTimings(
                holder.getPipeWorld().getGameTime(),
                getPipeLength(item.side)
        );

        items.add(item.timeToDest, item);
        sendItemDataToClient(item);
    }

    private ItemStack fireEventEjectIntoPipe(
            IFlowItems otherFlow,
            Direction to,
            ItemStack before,
            ItemStack excess
    ) {
        IPipeHolder holder = pipe.getHolder();

        return fireEventEjected(
                holder,
                new PipeEventItem.Ejected.IntoPipe(
                        holder,
                        this,
                        before,
                        excess,
                        to,
                        otherFlow
                )
        );
    }

    private ItemStack fireEventEjectIntoTile(
            BlockEntity tile,
            Direction to,
            ItemStack before,
            ItemStack excess
    ) {
        IPipeHolder holder = pipe.getHolder();

        return fireEventEjected(
                holder,
                new PipeEventItem.Ejected.IntoTile(
                        holder,
                        this,
                        before,
                        excess,
                        to,
                        tile
                )
        );
    }

    private static ItemStack fireEventEjected(
            IPipeHolder holder,
            PipeEventItem.Ejected event
    ) {
        holder.fireEvent(event);
        return event.getExcess();
    }

    private void dropItem(
            ItemStack stack,
            Direction motion,
            double speed
    ) {
        if (stack == null || stack.isEmpty()) {
            return;
        }

        IPipeHolder holder = pipe.getHolder();
        Level world = holder.getPipeWorld();
        BlockPos pos = holder.getPipePos();

        Vec3 direction = Vec3.atLowerCornerOf(motion.getNormal());

        double x = pos.getX() + 0.5 + direction.x * 0.5;
        double y = pos.getY() + 0.5 + direction.y * 0.5;
        double z = pos.getZ() + 0.5 + direction.z * 0.5;

        speed = (speed + 0.01) * 2.0;

        ItemEntity entity = new ItemEntity(world, x, y, z, stack);
        entity.setDeltaMovement(
                direction.x * speed,
                direction.y * speed,
                direction.z * speed
        );

        PipeEventItem.Drop drop = new PipeEventItem.Drop(
                holder,
                this,
                entity
        );

        holder.fireEvent(drop);

        if (entity.getItem().isEmpty() || !entity.isAlive()) {
            return;
        }

        world.addFreshEntity(entity);
    }

    @Override
    public boolean canInjectItems(Direction from) {
        return from != null && pipe.isConnected(from);
    }

    @Nonnull
    @Override
    public ItemStack injectItem(
            @Nonnull ItemStack stack,
            boolean doAdd,
            Direction from,
            @Nullable DyeColor colour,
            double speed
    ) {
        if (pipe.getHolder().getPipeWorld().isClientSide) {
            throw new IllegalStateException("Cannot inject items on the client side!");
        }

        if (!canInjectItems(from) || stack.isEmpty()) {
            return stack;
        }

        speed = Math.max(0.01, speed);

        PipeEventItem.TryInsert tryInsert = new PipeEventItem.TryInsert(
                pipe.getHolder(),
                this,
                colour,
                from,
                stack
        );

        pipe.getHolder().fireEvent(tryInsert);

        if (tryInsert.isCanceled() || tryInsert.accepted <= 0) {
            return stack;
        }

        ItemStack toSplit = stack.copy();
        ItemStack toInsert = toSplit.split(tryInsert.accepted);

        if (doAdd) {
            insertItemEvents(toInsert, colour, speed, from);
        }

        return toSplit;
    }

    @Override
    public void insertItemsForce(
            @Nonnull ItemStack stack,
            Direction from,
            @Nullable DyeColor colour,
            double speed
    ) {
        Level world = pipe.getHolder().getPipeWorld();

        if (world.isClientSide) {
            throw new IllegalStateException("Cannot inject items on the client side!");
        }

        if (stack.isEmpty()) {
            return;
        }

        speed = Math.max(0.01, speed);

        long now = world.getGameTime();

        TravellingItem item = new TravellingItem(stack.copy());

        if (from == null) {
            for (Direction direction : Direction.values()) {
                if (!pipe.isConnected(direction)) {
                    item.side = direction;
                    break;
                }
            }

            if (item.side == null) {
                item.side = Direction.UP;
            }
        } else {
            item.side = from;
        }

        item.toCenter = true;
        item.speed = speed;
        item.colour = colour;
        item.genTimings(now, 0);

        if (from != null) {
            item.tried.add(from);
        }

        items.add(item.timeToDest, item);
    }

    /** Used internally to split manual insertions from controlled extractions. */
    private void insertItemEvents(
            @Nonnull ItemStack toInsert,
            @Nullable DyeColor colour,
            double speed,
            Direction from
    ) {
        IPipeHolder holder = pipe.getHolder();

        PipeEventItem.OnInsert onInsert = new PipeEventItem.OnInsert(
                holder,
                this,
                colour,
                toInsert,
                from
        );

        holder.fireEvent(onInsert);

        if (onInsert.getStack().isEmpty()) {
            return;
        }

        long now = holder.getPipeWorld().getGameTime();

        TravellingItem item = new TravellingItem(
                onInsert.getStack().copy()
        );

        item.side = from;
        item.toCenter = true;
        item.speed = speed;
        item.colour = onInsert.colour;
        item.genTimings(now, getPipeLength(from));
        item.tried.add(from);

        addItemTryMerge(item);
    }

    private void addItemTryMerge(TravellingItem item) {
        for (List<TravellingItem> delayed : items.getAllElements()) {
            for (TravellingItem existing : delayed) {
                if (existing.mergeWith(item)) {
                    return;
                }
            }
        }

        items.add(item.timeToDest, item);
        sendItemDataToClient(item);
    }

    public boolean doesContainItems() {
        return items.getMaxDelay() > 0 || !postDropCache.isEmpty();
    }

    public boolean containsItemMatching(ItemStack filter) {
        if (filter.isEmpty()) {
            return doesContainItems();
        }

        for (List<TravellingItem> delayed : items.getAllElements()) {
            for (TravellingItem item : delayed) {
                if (ItemStack.isSameItemSameTags(filter, item.stack)) {
                    return true;
                }
            }
        }

        for (ItemStack stack : postDropCache) {
            if (ItemStack.isSameItemSameTags(filter, stack)) {
                return true;
            }
        }

        return false;
    }

    double getPipeLength(Direction side) {
        if (side == null) {
            return 0;
        }

        if (pipe.isConnected(side)) {
            if (pipe.getConnectedType(side) == ConnectedType.TILE) {
                return 0.75;
            }

            return 0.5;
        }

        return 0.25;
    }

    public List<TravellingItem> getAllItemsForRender() {
        List<TravellingItem> all = new ArrayList<>();

        for (List<TravellingItem> delayed : items.getAllElements()) {
            all.addAll(delayed);
        }

        return all;
    }
}
