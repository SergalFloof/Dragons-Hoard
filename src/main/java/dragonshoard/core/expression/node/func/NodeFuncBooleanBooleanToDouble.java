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

public class NodeFuncBooleanBooleanToDouble
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncBooleanBooleanToDouble function;
  private final StringFunctionTri stringFunction;

  public NodeFuncBooleanBooleanToDouble(String name, IFuncBooleanBooleanToDouble function) {
    this(function, (a, b) -> "[ boolean, boolean -> double ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncBooleanBooleanToDouble(IFuncBooleanBooleanToDouble function, StringFunctionTri stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncBooleanBooleanToDouble setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean b = stack.popBoolean();
    IExpressionNode.INodeBoolean a = stack.popBoolean();

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncBooleanBooleanToDouble {
    double apply(boolean param1Boolean1, boolean param1Boolean2); }
  public FuncBooleanBooleanToDouble create(IExpressionNode.INodeBoolean argA, IExpressionNode.INodeBoolean argB) {
    return new FuncBooleanBooleanToDouble(argA, argB);
  }

  public class FuncBooleanBooleanToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncBooleanBooleanToDouble(IExpressionNode.INodeBoolean argA, IExpressionNode.INodeBoolean argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeBoolean argA;
    public final IExpressionNode.INodeBoolean argB;

    public double evaluate() {
      return NodeFuncBooleanBooleanToDouble.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncBooleanBooleanToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncBooleanBooleanToDouble(a, b), (a, b) -> new FuncBooleanBooleanToDouble(a, b));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncBooleanBooleanToDouble(a, b), (a, b) -> NodeConstantDouble.of(NodeFuncBooleanBooleanToDouble.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncBooleanBooleanToDouble.this.canInline) {
        if (NodeFuncBooleanBooleanToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncBooleanBooleanToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncBooleanBooleanToDouble.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncBooleanBooleanToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncBooleanBooleanToDouble other = (FuncBooleanBooleanToDouble)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
