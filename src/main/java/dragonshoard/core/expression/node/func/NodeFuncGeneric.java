package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.api.IConstantNode;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeTypes;
import dragonshoard.core.expression.info.DependencyVisitorCollector;
import java.util.HashSet;
import java.util.Set;

public abstract class NodeFuncGeneric
  implements INodeFunc
{
  private final IExpressionNode node;
  protected final Class<?>[] types;
  protected final IVariableNode[] variables;

  public NodeFuncGeneric(IExpressionNode node, Class<?>[] types, IVariableNode[] nodes) {
    this.node = node;
    this.types = types;
    this.variables = nodes;

    if (types.length != nodes.length) {
      throw new IllegalArgumentException("Lengths did not match! (" + types.length + " vs " + nodes.length + ")");
    }
    for (int i = 0; i < types.length; i++) {
      Class<?> givenType = types[i];
      if (NodeTypes.getType((IExpressionNode)nodes[i]) != givenType) {
        throw new IllegalArgumentException("Types did not match! (given " + givenType + ", node is " + nodes[i]
            .getClass() + ")");
      }
    }
  }

  protected IExpressionNode[] popArgs(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode[] nodes = new IExpressionNode[this.types.length];
    for (int i = this.types.length; i > 0; i--) {
      nodes[i - 1] = stack.pop(this.types[i - 1]);
    }
    return nodes;
  }

  public String toString() {
    return "somefunc(" + this.node.toString() + ")";
  }

  protected abstract class Func implements IExpressionNode, IDependantNode {
    protected final IExpressionNode[] realArgs;

    public Func(IExpressionNode[] argsIn) {
      this.realArgs = argsIn;
    }

    protected void setupEvaluate(IExpressionNode[] nodes) {
      for (int i = 0; i < nodes.length; i++) {
        NodeFuncGeneric.this.variables[i].set(nodes[i]);
      }
    }

    protected NodeFuncGeneric.InlineType setupInline(IExpressionNode[] nodes) {
      NodeFuncGeneric.InlineType type = NodeFuncGeneric.InlineType.FULL;

      if (NodeFuncGeneric.this.node instanceof IDependantNode) {
        DependencyVisitorCollector c = DependencyVisitorCollector.createFullSearch();
        ((IDependantNode)NodeFuncGeneric.this.node).visitDependants((IDependancyVisitor)c);
        if (c.needsUnkown()) {
          type = NodeFuncGeneric.InlineType.PARTIAL;
        } else {
          Set<IExpressionNode> set = new HashSet<>(c.getMutableNodes());
          for (IExpressionNode n : this.realArgs) {
            set.remove(n);
          }
          if (!set.isEmpty()) {
            type = NodeFuncGeneric.InlineType.PARTIAL;
          }
        }
      }

      for (int i = 0; i < this.realArgs.length; i++) {
        IExpressionNode bef = this.realArgs[i];
        IExpressionNode aft = bef.inline();
        nodes[i] = aft;
        type = type.and(bef, aft);
      }
      return type;
    }

    protected String getArgsToString() {
      StringBuilder total = new StringBuilder("[");

      for (int i = 0; i < this.realArgs.length; i++) {
        if (i > 0) {
          total.append(", (");
        } else {
          total.append(" (");
        }

        total.append(this.realArgs[i].toString()).append(") ");
      }

      return total + "]";
    }

    public void visitDependants(IDependancyVisitor visitor) {
      visitor.dependOn(this.realArgs);
    }

    public String toString() {
      return "[" + getArgsToString() + " -> generic]";
    }
  }

  public enum InlineType {
    NONE,
    PARTIAL,
    FULL;

    public InlineType and(IExpressionNode before, IExpressionNode after) {
      if (this == PARTIAL) return PARTIAL;
      if (this == NONE) {
        return (before == after) ? NONE : PARTIAL;
      }
      return (after instanceof IConstantNode) ? FULL : PARTIAL;
    }
  }
}
