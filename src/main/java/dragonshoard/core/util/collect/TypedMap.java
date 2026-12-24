package dragonshoard.core.util.collect;

public interface TypedMap<V> {
  <T extends V> T get(Class<T> paramClass);
  
  void put(V paramV);
  
  void clear();
  
  void remove(V paramV);
}