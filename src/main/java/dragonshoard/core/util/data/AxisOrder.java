
package dragonshoard.core.util.data;

import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class AxisOrder {

    private static final Table<EnumAxisOrder, Inversion, AxisOrder> allOrders;

    public final EnumAxisOrder order;
    public final Inversion inversion;
    public final Direction first;
    public final Direction second;
    public final Direction third;

    static {
        ImmutableTable.Builder<EnumAxisOrder, Inversion, AxisOrder> builder =
                ImmutableTable.builder();

        for (EnumAxisOrder order : EnumAxisOrder.VALUES) {
            for (Inversion inversion : Inversion.VALUES) {
                builder.put(order, inversion, new AxisOrder(order, inversion));
            }
        }

        allOrders = builder.build();
    }

    private AxisOrder(EnumAxisOrder order, Inversion inversion) {
        this.order = order;
        this.inversion = inversion;
        this.first = Direction.fromAxisAndDirection(order.first, inversion.first);
        this.second = Direction.fromAxisAndDirection(order.second, inversion.second);
        this.third = Direction.fromAxisAndDirection(order.third, inversion.third);
    }

    public static AxisOrder readNbt(CompoundTag nbt) {
        return getFor(
                EnumAxisOrder.getOrder(nbt.getString("order")),
                Inversion.getFor(nbt.getString("inversion"))
        );
    }

    public CompoundTag writeNBT() {
        CompoundTag nbt = new CompoundTag();
        nbt.putString("order", order.name());
        nbt.putString("inversion", inversion.name());
        return nbt;
    }

    public static AxisOrder getFor(EnumAxisOrder order, Inversion inversion) {
        if (order == null) {
            throw new NullPointerException("order");
        }
        if (inversion == null) {
            throw new NullPointerException("inv");
        }

        AxisOrder axisOrder = allOrders.get(order, inversion);

        if (axisOrder == null) {
            throw new IllegalStateException(
                    "Tried to lookup " + order + ", " + inversion + " but failed!"
            );
        }

        return axisOrder;
    }

    @Override
    public String toString() {
        return first + ", " + second + ", " + third;
    }

    public AxisOrder invertFirst() {
        return allOrders.get(
                order,
                Inversion.getFor(first.getOpposite(), second, third)
        );
    }

    public AxisOrder invertSecond() {
        return allOrders.get(
                order,
                Inversion.getFor(first, second.getOpposite(), third)
        );
    }

    public AxisOrder invertThird() {
        return allOrders.get(
                order,
                Inversion.getFor(first, second, third.getOpposite())
        );
    }

    public AxisOrder invert(Direction.Axis axis) {
        if (axis == first.getAxis()) {
            return invertFirst();
        }
        if (axis == second.getAxis()) {
            return invertSecond();
        }
        return invertThird();
    }

    public enum Inversion {
        PPP,
        PPN,
        PNP,
        PNN,
        NPP,
        NPN,
        NNP,
        NNN;

        public static final Inversion[] VALUES = values();

        public final Direction.AxisDirection first;
        public final Direction.AxisDirection second;
        public final Direction.AxisDirection third;

        Inversion() {
            this.first = getFor(name().charAt(0));
            this.second = getFor(name().charAt(1));
            this.third = getFor(name().charAt(2));
        }

        private static Direction.AxisDirection getFor(char character) {
            if (character == 'P') {
                return Direction.AxisDirection.POSITIVE;
            }
            if (character == 'N') {
                return Direction.AxisDirection.NEGATIVE;
            }
            throw new Error("Unknown char " + character);
        }

        public static Inversion getFor(
                Direction first,
                Direction second,
                Direction third
        ) {
            return getFor(
                    first.getAxisDirection(),
                    second.getAxisDirection(),
                    third.getAxisDirection()
            );
        }

        public static Inversion getFor(
                Direction.AxisDirection first,
                Direction.AxisDirection second,
                Direction.AxisDirection third
        ) {
            return getFor(
                    first == Direction.AxisDirection.POSITIVE,
                    second == Direction.AxisDirection.POSITIVE,
                    third == Direction.AxisDirection.POSITIVE
            );
        }

        public static Inversion getFor(
                boolean first,
                boolean second,
                boolean third
        ) {
            if (first) {
                if (second) {
                    return third ? PPP : PPN;
                }
                return third ? PNP : PNN;
            }

            if (second) {
                return third ? NPP : NPN;
            }
            return third ? NNP : NNN;
        }

        public static Inversion getFor(String name) {
            if (name == null || name.length() != 3) {
                return PPP;
            }

            boolean first = name.charAt(0) == 'P';
            boolean second = name.charAt(1) == 'P';
            boolean third = name.charAt(2) == 'P';

            return getFor(first, second, third);
        }
    }
}
