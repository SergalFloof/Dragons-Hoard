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

public class NodeFuncDoubleToBoolean
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncDoubleToBoolean function;
  private final StringFunctionBi stringFunction;

  public NodeFuncDoubleToBoolean(String name, IFuncDoubleToBoolean function) {
    this(function, a -> "[ double -> boolean ] " + name + "(" + a + ")");
  }

  public NodeFuncDoubleToBoolean(IFuncDoubleToBoolean function, StringFunctionBi stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncDoubleToBoolean setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble a = stack.popDouble();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncDoubleToBoolean {
    boolean apply(double param1Double); }
  public FuncDoubleToBoolean create(IExpressionNode.INodeDouble argA) {
    return new FuncDoubleToBoolean(argA);
  }

  public class FuncDoubleToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncDoubleToBoolean(IExpressionNode.INodeDouble argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeDouble argA;

    public boolean evaluate() {
      return NodeFuncDoubleToBoolean.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncDoubleToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncDoubleToBoolean(a), a -> new FuncDoubleToBoolean(a));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncDoubleToBoolean(a), a -> NodeConstantBoolean.of(NodeFuncDoubleToBoolean.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncDoubleToBoolean.this.canInline) {
        if (NodeFuncDoubleToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncDoubleToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncDoubleToBoolean.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncDoubleToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncDoubleToBoolean other = (FuncDoubleToBoolean)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
