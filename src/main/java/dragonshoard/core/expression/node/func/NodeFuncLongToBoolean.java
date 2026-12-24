package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;
import java.util.Objects;

public class NodeFuncLongToBoolean
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncLongToBoolean function;
  private final StringFunctionBi stringFunction;

  public NodeFuncLongToBoolean(String name, IFuncLongToBoolean function) {
    this(function, a -> "[ long -> boolean ] " + name + "(" + a + ")");
  }

  public NodeFuncLongToBoolean(IFuncLongToBoolean function, StringFunctionBi stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncLongToBoolean setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncLongToBoolean {
    boolean apply(long param1Long); }
  public FuncLongToBoolean create(IExpressionNode.INodeLong argA) {
    return new FuncLongToBoolean(argA);
  }

  public class FuncLongToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncLongToBoolean(IExpressionNode.INodeLong argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeLong argA;

    public boolean evaluate() {
      return NodeFuncLongToBoolean.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncLongToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncLongToBoolean(a), a -> new FuncLongToBoolean(a));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncLongToBoolean(a), a -> NodeConstantBoolean.of(NodeFuncLongToBoolean.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongToBoolean.this.canInline) {
        if (NodeFuncLongToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncLongToBoolean.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongToBoolean other = (FuncLongToBoolean)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
