
package dragonshoard.core.util.data;

import dragonshoard.api.core.IConvertable;

public interface IReference<T> {

    T get();

    void set(T value);

    boolean canSet(T value);

    Class<T> getHeldType();

    default void setIfCan(Object value) {
        T converted = convertToType(value);

        if (converted == null && value != null) {
            return;
        }

        if (canSet(converted)) {
            set(converted);
        }
    }

    default T convertToType(Object value) {
        if (getHeldType().isInstance(value)) {
            return getHeldType().cast(value);
        }

        if (value instanceof IConvertable) {
            return (T) ((IConvertable) value).convertTo(getHeldType());
        }

        return null;
    }
}
