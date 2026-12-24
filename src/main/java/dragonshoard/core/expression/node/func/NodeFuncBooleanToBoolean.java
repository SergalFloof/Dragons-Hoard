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

public class NodeFuncBooleanToBoolean
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncBooleanToBoolean function;
  private final StringFunctionBi stringFunction;

  public NodeFuncBooleanToBoolean(String name, IFuncBooleanToBoolean function) {
    this(function, a -> "[ boolean -> boolean ] " + name + "(" + a + ")");
  }

  public NodeFuncBooleanToBoolean(IFuncBooleanToBoolean function, StringFunctionBi stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncBooleanToBoolean setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean a = stack.popBoolean();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncBooleanToBoolean {
    boolean apply(boolean param1Boolean); }
  public FuncBooleanToBoolean create(IExpressionNode.INodeBoolean argA) {
    return new FuncBooleanToBoolean(argA);
  }

  public class FuncBooleanToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncBooleanToBoolean(IExpressionNode.INodeBoolean argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeBoolean argA;

    public boolean evaluate() {
      return NodeFuncBooleanToBoolean.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncBooleanToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncBooleanToBoolean(a), a -> new FuncBooleanToBoolean(a));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncBooleanToBoolean(a), a -> NodeConstantBoolean.of(NodeFuncBooleanToBoolean.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncBooleanToBoolean.this.canInline) {
        if (NodeFuncBooleanToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncBooleanToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncBooleanToBoolean.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncBooleanToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncBooleanToBoolean other = (FuncBooleanToBoolean)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
