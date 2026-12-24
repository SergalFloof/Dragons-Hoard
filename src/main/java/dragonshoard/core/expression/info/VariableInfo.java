package dragonshoard.core.expression.info;

import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.expression.node.value.NodeVariableBoolean;
import dragonshoard.core.expression.node.value.NodeVariableDouble;
import dragonshoard.core.expression.node.value.NodeVariableLong;
import dragonshoard.core.expression.node.value.NodeVariableObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.DoublePredicate;
import java.util.function.LongPredicate;
import java.util.function.Predicate;

public abstract class VariableInfo<N extends IVariableNode>
{
  public final N node;
  public CacheType cacheType = CacheType.NEVER;

  public boolean setIsComplete = false;

  public VariableInfo(N node) {
    this.node = node;
  }

  public String toString() {
    return this.node.toString();
  }

  public abstract Collection<?> getPossibleValues();

  public abstract boolean shouldCacheCurrentValue();

  public abstract int getCurrentOrdinal();

  public enum CacheType
  {
    NEVER,
    MATCHES_EXP,
    IN_SET,
    ALWAYS;
  }

  public static class VariableInfoObject<T> extends VariableInfo<NodeVariableObject<T>> {
    public final List<T> possibleValues = new ArrayList<>();
    public Predicate<T> shouldCacheFunc = this.possibleValues::contains;

    public VariableInfoObject(NodeVariableObject<T> node) {
      super(node);
    }

    public Collection<?> getPossibleValues() {
      return this.possibleValues;
    }

    public boolean shouldCacheCurrentValue() {
      switch (this.cacheType) {
        case FALSE:
          return false;
        case TRUE:
          return this.shouldCacheFunc.test((T)this.node.value);
        case FALSE_TRUE:
          return this.possibleValues.contains(this.node.value);
        case null:
          return true;
      }
      throw new IllegalStateException("Unknown CacheType " + this.cacheType);
    }

    public int getCurrentOrdinal() {
      return this.possibleValues.indexOf(this.node.value);
    }
  }

  public static class VariableInfoLong extends VariableInfo<NodeVariableLong> {
    public final List<Long> possibleValues = new ArrayList<>();
    public LongPredicate shouldCacheFunc = this.possibleValues::contains;

    public VariableInfoLong(NodeVariableLong node) {
      super(node);
    }

    public Collection<Long> getPossibleValues() {
      return this.possibleValues;
    }

    public boolean shouldCacheCurrentValue() {
      switch (this.cacheType) {
        case FALSE:
          return false;
        case TRUE:
          return this.shouldCacheFunc.test(this.node.value);
        case FALSE_TRUE:
          return this.possibleValues.contains(Long.valueOf(this.node.value));
        case null:
          return true;
      }
      throw new IllegalStateException("Unknown CacheType " + this.cacheType);
    }

    public int getCurrentOrdinal() {
      return this.possibleValues.indexOf(Long.valueOf(this.node.value));
    }
  }

  public static class VariableInfoDouble extends VariableInfo<NodeVariableDouble> {
    public final List<Double> possibleValues = new ArrayList<>();
    public DoublePredicate shouldCacheFunc = this.possibleValues::contains;

    public VariableInfoDouble(NodeVariableDouble node) {
      super(node);
    }

    public Collection<Double> getPossibleValues() {
      return this.possibleValues;
    }

    public boolean shouldCacheCurrentValue() {
      switch (this.cacheType) {
        case FALSE:
          return false;
        case TRUE:
          return this.shouldCacheFunc.test(this.node.value);
        case FALSE_TRUE:
          return this.possibleValues.contains(Double.valueOf(this.node.value));
        case null:
          return true;
      }
      throw new IllegalStateException("Unknown CacheType " + this.cacheType);
    }

    public int getCurrentOrdinal() {
      return this.possibleValues.indexOf(Double.valueOf(this.node.value));
    }
  }

  public static class VariableInfoBoolean extends VariableInfo<NodeVariableBoolean> {
    public enum BooleanPossibilities {
      FALSE((String)new Boolean[] { Boolean.FALSE }),
      TRUE((String)new Boolean[] { Boolean.TRUE }),
      FALSE_TRUE((String)new Boolean[] { Boolean.FALSE, Boolean.TRUE });

      public final Collection<Boolean> possible;

      BooleanPossibilities(Boolean... possible) {
        this.possible = Arrays.asList(possible);
      }
    }

    public BooleanPossibilities possibleValues = BooleanPossibilities.FALSE_TRUE;

    public VariableInfoBoolean(NodeVariableBoolean node) {
      super(node);
      this.cacheType = VariableInfo.CacheType.ALWAYS;
      this.setIsComplete = true;
    }

    public Collection<Boolean> getPossibleValues() {
      return this.possibleValues.possible;
    }

    public boolean shouldCacheCurrentValue() {
      switch (this.cacheType) {
        case FALSE:
          return false;
        case TRUE:
        case FALSE_TRUE:
          switch (this.possibleValues) {
            case FALSE:
              return !this.node.value;
            case TRUE:
              return this.node.value;
          }
          return true;

        case null:
          return true;
      }
      throw new IllegalStateException("Unknown CacheType " + this.cacheType);
    }

    public int getCurrentOrdinal() {
      boolean current = this.node.value;
      switch (this.possibleValues) {
        case FALSE:
          return current ? -1 : 0;

        case TRUE:
          return current ? 0 : -1;
      }

      return current ? 1 : 0;
    }
  }
}
