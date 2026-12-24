package dragonshoard.core.util.collect;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;

public class TypedMapDirect<V> implements TypedMap<V> {

    private final Map<Class<?>, V> internalMap = new HashMap<>();

    @Nullable
    @Override
    public <T extends V> T get(Class<T> clazz) {
        return clazz.cast(internalMap.get(clazz));
    }

    @Override
    public void put(V value) {
        internalMap.put(value.getClass(), value);
    }

    @Override
    public void clear() {
        internalMap.clear();
    }

    @Override
    public void remove(V value) {
        internalMap.remove(value.getClass(), value);
    }
}