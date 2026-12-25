package dragonshoard.misc.pipes.core.flow;

import java.util.EnumSet;
import java.util.function.Supplier;

import javax.annotation.Nonnull;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;

public class TravellingItem {
    @Nonnull
    public final Supplier<ItemStack> clientItemLink;

    public int stackSize;
    public DyeColor colour;

    @Nonnull
    ItemStack stack;

    int id = 0;
    boolean toCenter;
    double speed = 0.05;

    long tickStarted;
    long tickFinished;
    int timeToDest;

    Direction side;

    EnumSet<Direction> tried = EnumSet.noneOf(Direction.class);

    boolean isPhantom = false;

    public TravellingItem(@Nonnull ItemStack stack) {
        this.stack = stack;
        this.clientItemLink = () -> ItemStack.EMPTY;
    }

    public TravellingItem(Supplier<ItemStack> clientStackLink, int count) {
        this.clientItemLink = () -> {
            ItemStack result = clientStackLink.get();
            return result == null ? ItemStack.EMPTY : result;
        };
        this.stackSize = count;
        this.stack = ItemStack.EMPTY;
    }

    public TravellingItem(CompoundTag nbt, long tickNow) {
        clientItemLink = () -> ItemStack.EMPTY;
        stack = ItemStack.of(nbt.getCompound("stack"));

        int colourId = nbt.getInt("colour");
        colour = colourId < 0 ? null : DyeColor.byId(colourId);

        toCenter = nbt.getBoolean("toCenter");
        speed = nbt.getDouble("speed");

        if (speed < 0.001) {
            speed = 0.001;
        }

        tickStarted = nbt.getLong("tickStarted") + tickNow;
        tickFinished = nbt.getLong("tickFinished") + tickNow;
        timeToDest = nbt.getInt("timeToDest");

        side = nbt.contains("side")
                ? Direction.byName(nbt.getString("side"))
                : null;

        if (side == null || timeToDest == 0) {
            toCenter = true;
        }

        tried = EnumSet.noneOf(Direction.class);
        ListTag triedTags = nbt.getList("tried", CompoundTag.TAG_STRING);

        for (int i = 0; i < triedTags.size(); i++) {
            Direction direction = Direction.byName(triedTags.getString(i));
            if (direction != null) {
                tried.add(direction);
            }
        }

        isPhantom = nbt.getBoolean("isPhantom");
    }

    public CompoundTag writeToNbt(long tickNow) {
        CompoundTag nbt = new CompoundTag();

        nbt.put("stack", stack.save(new CompoundTag()));
        nbt.putInt("colour", colour == null ? -1 : colour.getId());
        nbt.putBoolean("toCenter", toCenter);
        nbt.putDouble("speed", speed);
        nbt.putLong("tickStarted", tickStarted - tickNow);
        nbt.putLong("tickFinished", tickFinished - tickNow);
        nbt.putInt("timeToDest", timeToDest);

        if (side != null) {
            nbt.putString("side", side.getName());
        }

        ListTag triedTags = new ListTag();
        for (Direction direction : tried) {
            triedTags.add(net.minecraft.nbt.StringTag.valueOf(direction.getName()));
        }
        nbt.put("tried", triedTags);

        if (isPhantom) {
            nbt.putBoolean("isPhantom", true);
        }

        return nbt;
    }

    public int getCurrentDelay(long tickNow) {
        long diff = tickFinished - tickNow;
        return diff < 0 ? 0 : (int) diff;
    }

    public double getWayThrough(long now) {
        long diff = tickFinished - tickStarted;
        long nowDiff = now - tickStarted;
        return nowDiff / (double) diff;
    }

    public void genTimings(long now, double distance) {
        tickStarted = now;
        timeToDest = (int) Math.ceil(distance / speed);
        tickFinished = now + timeToDest;
    }

    public boolean canMerge(TravellingItem with) {
        if (isPhantom || with.isPhantom) {
            return false;
        }

        return toCenter == with.toCenter
                && colour == with.colour
                && side == with.side
                && Math.abs(tickFinished - with.tickFinished) < 4
                && stack.getMaxStackSize() >= stack.getCount() + with.stack.getCount()
                && ItemStack.isSameItemSameTags(stack, with.stack);
    }

    public boolean mergeWith(TravellingItem with) {
        if (canMerge(with)) {
            stack.grow(with.stack.getCount());
            return true;
        }

        return false;
    }

    public Vec3 interpolatePosition(
            Vec3 start,
            Vec3 end,
            long tick,
            float partialTicks
    ) {
        long diff = tickFinished - tickStarted;
        long nowDiff = tick - tickStarted;

        double interpMul = (nowDiff + partialTicks) / diff;

        if (interpMul <= 0) {
            return start;
        }
        if (interpMul >= 1) {
            return end;
        }

        return start.lerp(end, interpMul);
    }

    public Vec3 getRenderPosition(
            BlockPos pos,
            long tick,
            float partialTicks,
            PipeFlowItems flow
    ) {
        long diff = tickFinished - tickStarted;
        long afterTick = tick - tickStarted;

        double interp = (afterTick + partialTicks) / diff;
        interp = Math.max(0, Math.min(1, interp));

        Vec3 center = Vec3.atCenterOf(pos);
        Vec3 vecSide = side == null
                ? center
                : center.add(
                        side.getStepX() * flow.getPipeLength(side),
                        side.getStepY() * flow.getPipeLength(side),
                        side.getStepZ() * flow.getPipeLength(side)
                );

        Vec3 vecFrom = toCenter ? vecSide : center;
        Vec3 vecTo = toCenter ? center : vecSide;

        return vecFrom.lerp(vecTo, interp);
    }

    public Direction getRenderDirection(long tick, float partialTicks) {
        if (toCenter) {
            return side == null ? null : side.getOpposite();
        }

        return side;
    }

    public boolean isVisible() {
        return true;
    }
}