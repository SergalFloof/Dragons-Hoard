
package dragonshoard.forestry.core.utils;

import javax.annotation.Nullable;

@FunctionalInterface
public interface IValidator<V> {
    boolean isValid(@Nullable V value);
}
