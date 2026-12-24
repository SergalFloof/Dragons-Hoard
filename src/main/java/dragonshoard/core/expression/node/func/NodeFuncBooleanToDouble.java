package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeConstantDouble;
import java.util.Objects;

public class NodeFuncBooleanToDouble
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncBooleanToDouble function;
  private final StringFunctionBi stringFunction;

  public NodeFuncBooleanToDouble(String name, IFuncBooleanToDouble function) {
    this(function, a -> "[ boolean -> double ] " + name + "(" + a + ")");
  }

  public NodeFuncBooleanToDouble(IFuncBooleanToDouble function, StringFunctionBi stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncBooleanToDouble setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean a = stack.popBoolean();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncBooleanToDouble {
    double apply(boolean param1Boolean); }
  public FuncBooleanToDouble create(IExpressionNode.INodeBoolean argA) {
    return new FuncBooleanToDouble(argA);
  }

  public class FuncBooleanToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncBooleanToDouble(IExpressionNode.INodeBoolean argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeBoolean argA;

    public double evaluate() {
      return NodeFuncBooleanToDouble.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncBooleanToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncBooleanToDouble(a), a -> new FuncBooleanToDouble(a));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncBooleanToDouble(a), a -> NodeConstantDouble.of(NodeFuncBooleanToDouble.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncBooleanToDouble.this.canInline) {
        if (NodeFuncBooleanToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncBooleanToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncBooleanToDouble.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncBooleanToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncBooleanToDouble other = (FuncBooleanToDouble)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
