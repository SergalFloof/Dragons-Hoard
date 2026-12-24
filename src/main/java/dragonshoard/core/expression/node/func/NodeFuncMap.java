package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IConstantNode;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeVariableObject;
import java.util.EnumMap;
import java.util.Map;

public class NodeFuncMap<K extends Enum<K>, V>
  implements INodeFunc.INodeFuncObject<V>
{
  private final Class<K> keyClass;
  private final Class<V> valueClass;
  private final Map<K, NodeVariableObject<V>> variableMap;
  private final NodeVariableObject<V> nullEntry;

  @SuppressWarnings({ "unchecked", "rawtypes" })
public NodeFuncMap(Class<K> keyClass, Class<V> valueClass) {
    this.keyClass = keyClass;
    this.valueClass = valueClass;
    this.variableMap = new EnumMap<>(keyClass);
    for (Enum enum_ : (Enum[])keyClass.getEnumConstants()) {
      this.variableMap.put((K)enum_, new NodeVariableObject("entry_" + enum_.name(), valueClass));
    }
    this.nullEntry = new NodeVariableObject("null_entry", valueClass);
  }

  public void putAll(Map<K, V> map) {
    for (Map.Entry<K, V> entry : map.entrySet()) {
      put(entry.getKey(), entry.getValue());
    }
  }

  @SuppressWarnings({ "unchecked", "rawtypes" })
public void putAll(V value) {
    this.nullEntry.set(value);
    for ( Enum enum_ : (Enum[])this.keyClass.getEnumConstants()) {
      put((K)enum_, value);
    }
  }

  public void put(K key, V value) {
    if (key == null) {
      this.nullEntry.set(value);
    } else {
      IVariableNode.IVariableNodeObject<V> node = (IVariableNode.IVariableNodeObject<V>)this.variableMap.get(key);
      if (node == null) {
        throw new IllegalArgumentException("Unknown enum key " + key + " for " + key.getClass());
      }
      node.set(value);
    }
  }

  public NodeVariableObject<V> get(K key) {
    if (key == null) {
      return this.nullEntry;
    }
    NodeVariableObject<V> node = this.variableMap.get(key);
    if (node == null) {
      throw new IllegalArgumentException("Unknown enum key " + key + " for " + key.getClass());
    }
    return node;
  }

  public IExpressionNode.INodeObject<V> getNode(INodeStack stack) throws InvalidExpressionException {
    return new Node(stack.popObject(this.keyClass));
  }

  public Class<V> getType() {
    return this.valueClass;
  }

  private class Node
    implements IExpressionNode.INodeObject<V>, IDependantNode {
    private final IExpressionNode.INodeObject<K> input;

    public Node(IExpressionNode.INodeObject<K> input) {
      this.input = input;
    }

    public void visitDependants(IDependancyVisitor visitor) {
      visitor.dependOn((IExpressionNode)NodeFuncMap.this.nullEntry);
      visitor.dependOnNodes(NodeFuncMap.this.variableMap.values());
    }

    
    public V evaluate() {
        return NodeFuncMap.this.get(this.input.evaluate()).evaluate();
    }

    public Class<V> getType() {
      return NodeFuncMap.this.valueClass;
    }

    public IExpressionNode.INodeObject<V> inline() {
        return NodeInliningHelper.<
                IExpressionNode.INodeObject<K>,
                IExpressionNode.INodeObject<V>
                >tryInline(
            this,
            this.input,
            input -> new Node(input),
            input -> {
                assert input instanceof IConstantNode;
                K key = input.evaluate();
                return NodeFuncMap.this.get(key).inline();
            }
        );
    }  }
}
