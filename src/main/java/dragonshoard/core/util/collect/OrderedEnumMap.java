package dragonshoard.core.util.collect;

import java.util.Arrays;
import java.util.Objects;

public final class OrderedEnumMap<E extends Enum<E>> {

    private final int[] indexes;
    private final E[] order;

    @SafeVarargs
    public OrderedEnumMap(Class<E> enumClass, E... order) {
        Objects.requireNonNull(enumClass, "enumClass");
        Objects.requireNonNull(order, "order");

        if (order.length == 0) {
            throw new IllegalArgumentException(
                    "The rotation order cannot be empty."
            );
        }

        this.order = Arrays.copyOf(order, order.length);
        this.indexes = new int[enumClass.getEnumConstants().length];

        Arrays.fill(this.indexes, -1);

        for (int i = 0; i < this.order.length; i++) {
            E value = Objects.requireNonNull(
                    this.order[i],
                    "Order entries cannot be null."
            );

            if (value.getDeclaringClass() != enumClass) {
                throw new IllegalArgumentException(
                        "All entries must belong to " + enumClass.getName()
                );
            }

            if (indexes[value.ordinal()] != -1) {
                throw new IllegalArgumentException(
                        "Duplicate enum entry: " + value
                );
            }

            indexes[value.ordinal()] = i;
        }
    }

    public int indexOf(E value) {
        if (value == null) {
            return -1;
        }

        return indexes[value.ordinal()];
    }

    public E get(int index) {
        return order[index];
    }

    public E[] getOrder() {
        return Arrays.copyOf(order, order.length);
    }

    public int getOrderLength() {
        return order.length;
    }

    public E next(E value) {
        int index = indexOf(value);

        if (index < 0) {
            return order[0];
        }

        return order[(index + 1) % order.length];
    }

    public E previous(E value) {
        int index = indexOf(value);

        if (index < 0) {
            return order[order.length - 1];
        }

        return order[
                (index - 1 + order.length) % order.length
        ];
    }
}