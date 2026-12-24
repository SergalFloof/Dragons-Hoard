
package dragonshoard.core.util.data;

import java.util.Iterator;

import javax.annotation.Nonnull;

import dragonshoard.api.core.IBox;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;

public class BoxIterator implements Iterator<BlockPos> {

    @Nonnull
    private final BlockPos min;
    @Nonnull
    private final BlockPos max;

    private final boolean invert;
    private final boolean repeat;

    private AxisOrder order;
    private BlockPos current;
    private boolean hasRepeated;

    public BoxIterator(IBox box, AxisOrder order, boolean invert) {
        this(box.min(), box.max(), order, invert);
    }

    public BoxIterator(BlockPos min, BlockPos max, AxisOrder order, boolean invert) {
        this(min, max, invert, false, order, null);
    }

    private BoxIterator(
            BlockPos min,
            BlockPos max,
            boolean invert,
            boolean repeat,
            AxisOrder order,
            BlockPos current
    ) {
        if (min == null) throw new NullPointerException("min");
        if (max == null) throw new NullPointerException("max");
        if (order == null) throw new NullPointerException("order");

        this.min = min;
        this.max = max;
        this.invert = invert;
        this.repeat = repeat;
        this.order = order;
        this.current = current == null ? getStart() : current;
    }

    public static BoxIterator readFromNbt(CompoundTag nbt) {
        BlockPos min = readPosition(nbt, "min");
        BlockPos max = readPosition(nbt, "max");

        boolean invert = nbt.getBoolean("invert");
        boolean repeat = nbt.getBoolean("repeat");

        AxisOrder order = AxisOrder.readNbt(nbt.getCompound("order"));
        BlockPos current = readPosition(nbt, "current");

        if (min == null || max == null || order == null) {
            return null;
        }

        return new BoxIterator(min, max, invert, repeat, order, current);
    }

    public CompoundTag writeToNbt() {
        CompoundTag nbt = new CompoundTag();

        writePosition(nbt, "min", min);
        writePosition(nbt, "max", max);

        nbt.putBoolean("invert", invert);
        nbt.putBoolean("repeat", repeat);
        nbt.put("order", order.writeNBT());

        if (current != null) {
            writePosition(nbt, "current", current);
        }

        return nbt;
    }

    private static BlockPos readPosition(CompoundTag nbt, String key) {
        if (!nbt.contains(key)) {
            return null;
        }

        int[] values = nbt.getIntArray(key);

        if (values.length == 3) {
            return new BlockPos(values[0], values[1], values[2]);
        }

        CompoundTag position = nbt.getCompound(key);

        if (position.contains("x") && position.contains("y") && position.contains("z")) {
            return new BlockPos(
                    position.getInt("x"),
                    position.getInt("y"),
                    position.getInt("z")
            );
        }

        return null;
    }

    private static void writePosition(CompoundTag nbt, String key, BlockPos pos) {
        nbt.putIntArray(key, new int[] {
                pos.getX(),
                pos.getY(),
                pos.getZ()
        });
    }

    private BlockPos getStart() {
        BlockPos pos = BlockPos.ZERO;
        pos = replace(pos, order.first);
        pos = replace(pos, order.second);
        return replace(pos, order.third);
    }

    private BlockPos replace(BlockPos toReplace, Direction direction) {
        BlockPos with = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? min : max;

        return replaceValue(
                toReplace,
                direction.getAxis(),
                getValue(with, direction.getAxis())
        );
    }

    public BlockPos getCurrent() {
        return current;
    }

    @Nonnull
    public BlockPos getMin() {
        return min;
    }

    @Nonnull
    public BlockPos getMax() {
        return max;
    }

    public boolean isInvert() {
        return invert;
    }

    public boolean isRepeat() {
        return repeat;
    }

    public AxisOrder getOrder() {
        return order;
    }

    @Override
    public String toString() {
        return "{BoxIterator [" + min + "] -> [" + max + "] @ "
                + current + " order: [" + order + "]"
                + (invert ? " inverting" : "")
                + (repeat ? " repeating" : "") + " }";
    }

    public BlockPos advance() {
        if (current == null) {
            current = getStart();
            return getCurrent();
        }

        current = increment(current, order.first);

        if (shouldReset(order.first)) {
            if (invert) {
                order = order.invertFirst();
            }

            current = replace(current, order.first);
            current = increment(current, order.second);

            if (shouldReset(order.second)) {
                if (invert) {
                    order = order.invertSecond();
                }

                current = replace(current, order.second);
                current = increment(current, order.third);

                if (shouldReset(order.third)) {
                    if (repeat) {
                        if (invert) {
                            order = order.invertThird();
                        }

                        current = replace(current, order.third);
                        hasRepeated = true;
                    } else {
                        current = null;
                    }
                }
            }
        }

        return getCurrent();
    }

    private static BlockPos increment(BlockPos pos, Direction direction) {
        int diff = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? 1 : -1;

        int value = getValue(pos, direction.getAxis()) + diff;

        return replaceValue(pos, direction.getAxis(), value);
    }

    private boolean shouldReset(Direction direction) {
        int lastReturned = getValue(current, direction.getAxis());

        BlockPos target = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? max : min;

        int to = getValue(target, direction.getAxis());

        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? lastReturned > to
                : lastReturned < to;
    }

    public boolean contains(BlockPos pos) {
        return pos.getX() >= min.getX() && pos.getX() <= max.getX()
                && pos.getY() >= min.getY() && pos.getY() <= max.getY()
                && pos.getZ() >= min.getZ() && pos.getZ() <= max.getZ();
    }

    public boolean willVisit(BlockPos pos) {
        if (!contains(pos)) {
            return false;
        }

        if (current == null) {
            return true;
        }

        return compare(pos) < 0;
    }

    public boolean hasVisited(BlockPos pos) {
        if (!contains(pos)) {
            return false;
        }

        if (current == null && !hasRepeated) {
            return false;
        }

        return compare(pos) >= 0;
    }

    private int compare(BlockPos pos) {
        int cmp = compare(pos, order.third);

        if (cmp != 0) {
            return cmp;
        }

        cmp = compare(pos, order.second);

        if (cmp != 0) {
            return cmp;
        }

        return compare(pos, order.first);
    }

    private int compare(BlockPos pos, Direction direction) {
        int argumentValue = getValue(pos, direction.getAxis());
        int currentValue = getValue(current, direction.getAxis());

        int sign = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? 1 : -1;

        return (currentValue - argumentValue) * sign;
    }

    public void moveTo(BlockPos pos) {
        if (!contains(pos)) {
            throw new IllegalArgumentException(
                    "This " + this + " doesn't contain " + pos + "!"
            );
        }

        Direction a = order.first;
        Direction b = order.second;
        Direction c = order.third;

        int valueA = getValue(pos, a.getAxis());
        int valueB = getValue(pos, b.getAxis());
        int valueC = getValue(pos, c.getAxis());

        int boundA = getValue(max, min, a);
        int boundB = getValue(max, min, b);
        int boundC = getValue(max, min, c);

        if (!invert) {
            if (valueA != boundA) {
                current = pos.relative(a.getOpposite());
                return;
            }

            if (valueB != boundB) {
                current = pos.relative(b.getOpposite());
                current = replaceValue(current, a.getAxis(), getValue(min, a.getAxis()));
                return;
            }

            if (valueC != boundC) {
                current = pos.relative(c.getOpposite());
                current = replaceValue(current, a.getAxis(), getValue(min, a.getAxis()));
                current = replaceValue(current, b.getAxis(), getValue(min, b.getAxis()));
                return;
            }

            current = null;
            return;
        }

        if (current == null) {
            current = getStart();
        }

        int db = compare(pos, b);
        int dc = compare(pos, c);

        BlockPos size = max.subtract(min);
        int sizeB = 1 + getValue(size, b.getAxis());

        if ((dc * sizeB + db) % 2 == 1) {
            order = order.invertFirst();
        }

        if (dc % 2 == 1) {
            order = order.invertSecond();
        }

        a = order.first;
        b = order.second;
        c = order.third;

        boundA = getValue(max, min, a);
        boundB = getValue(max, min, b);
        boundC = getValue(max, min, c);

        if (valueA != boundA) {
            current = pos.relative(order.first.getOpposite());
        } else if (valueB != boundB) {
            current = pos.relative(order.second.getOpposite());
            order = order.invertFirst();
        } else if (valueC != boundC) {
            current = pos.relative(order.third.getOpposite());
            order = order.invertFirst();
            order = order.invertSecond();
        } else {
            current = null;
        }
    }

    public boolean hasFinished() {
        return current == null;
    }

    @Override
    public boolean hasNext() {
        return !hasFinished();
    }

    @Override
    public BlockPos next() {
        BlockPos result = current;
        advance();
        return result;
    }

    private static int getValue(Vec3i pos, Direction.Axis axis) {
        return switch (axis) {
            case X -> pos.getX();
            case Y -> pos.getY();
            case Z -> pos.getZ();
        };
    }

    private static int getValue(BlockPos max, BlockPos min, Direction direction) {
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? getValue(max, direction.getAxis())
                : getValue(min, direction.getAxis());
    }

    private static BlockPos replaceValue(BlockPos pos, Direction.Axis axis, int value) {
        return switch (axis) {
            case X -> new BlockPos(value, pos.getY(), pos.getZ());
            case Y -> new BlockPos(pos.getX(), value, pos.getZ());
            case Z -> new BlockPos(pos.getX(), pos.getY(), value);
        };
    }
}
