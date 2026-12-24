
package dragonshoard.core.util.data;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import net.minecraft.core.Direction;

public enum EnumAxisOrder {
    XYZ(Direction.Axis.X, Direction.Axis.Y, Direction.Axis.Z),
    XZY(Direction.Axis.X, Direction.Axis.Z, Direction.Axis.Y),
    YXZ(Direction.Axis.Y, Direction.Axis.X, Direction.Axis.Z),
    YZX(Direction.Axis.Y, Direction.Axis.Z, Direction.Axis.X),
    ZXY(Direction.Axis.Z, Direction.Axis.X, Direction.Axis.Y),
    ZYX(Direction.Axis.Z, Direction.Axis.Y, Direction.Axis.X);

    public static final EnumAxisOrder[] VALUES = values();

    private static final Map<String, EnumAxisOrder> orderMap;

    public final Direction.Axis first;
    public final Direction.Axis second;
    public final Direction.Axis third;

    static {
        ImmutableMap.Builder<String, EnumAxisOrder> builder =
                ImmutableMap.builder();

        for (EnumAxisOrder order : values()) {
            builder.put(order.name(), order);
        }

        orderMap = builder.build();
    }

    EnumAxisOrder(Direction.Axis first, Direction.Axis second, Direction.Axis third) {
        this.first = first;
        this.second = second;
        this.third = third;
    }

    public static EnumAxisOrder getOrder(String name) {
        EnumAxisOrder order = orderMap.get(name);
        return order == null ? XZY : order;
    }

    public static EnumAxisOrder getOrder(Direction.Axis first, Direction.Axis second) {
        if (first == Direction.Axis.X) {
            return second == Direction.Axis.Y ? XYZ : XZY;
        }
        if (first == Direction.Axis.Y) {
            return second == Direction.Axis.X ? YXZ : YZX;
        }
        return second == Direction.Axis.X ? ZXY : ZYX;
    }

    public AxisOrder getMinToMaxOrder() {
        return AxisOrder.getFor(this, AxisOrder.Inversion.PPP);
    }

    public AxisOrder getMaxToMinOrder() {
        return AxisOrder.getFor(this, AxisOrder.Inversion.NNN);
    }
}
