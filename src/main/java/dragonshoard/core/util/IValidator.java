
package dragonshoard.core.util;

import javax.annotation.Nullable;

@FunctionalInterface
public interface IValidator<V> {
    boolean isValid(@Nullable V value);
}
