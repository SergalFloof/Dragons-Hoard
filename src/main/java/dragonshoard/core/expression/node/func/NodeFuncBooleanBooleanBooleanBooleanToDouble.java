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

public class NodeFuncBooleanBooleanBooleanBooleanToDouble
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncBooleanBooleanBooleanBooleanToDouble function;
  private final StringFunctionPenta stringFunction;

  public NodeFuncBooleanBooleanBooleanBooleanToDouble(String name, IFuncBooleanBooleanBooleanBooleanToDouble function) {
    this(function, (a, b, c, d) -> "[ boolean, boolean, boolean, boolean -> double ] " + name + "(" + a + ", " + b + ", " + c + ", " + d + ")");
  }

  public NodeFuncBooleanBooleanBooleanBooleanToDouble(IFuncBooleanBooleanBooleanBooleanToDouble function, StringFunctionPenta stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}", "{D}");
  }

  public NodeFuncBooleanBooleanBooleanBooleanToDouble setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean d = stack.popBoolean();
    IExpressionNode.INodeBoolean c = stack.popBoolean();
    IExpressionNode.INodeBoolean b = stack.popBoolean();
    IExpressionNode.INodeBoolean a = stack.popBoolean();

    return create(a, b, c, d);
  }
  @FunctionalInterface
  public static interface IFuncBooleanBooleanBooleanBooleanToDouble {
    double apply(boolean param1Boolean1, boolean param1Boolean2, boolean param1Boolean3, boolean param1Boolean4); }
  public FuncBooleanBooleanBooleanBooleanToDouble create(IExpressionNode.INodeBoolean argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC, IExpressionNode.INodeBoolean argD) {
    return new FuncBooleanBooleanBooleanBooleanToDouble(argA, argB, argC, argD);
  }

  public class FuncBooleanBooleanBooleanBooleanToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeBoolean argA;
    public final IExpressionNode.INodeBoolean argB;

    public FuncBooleanBooleanBooleanBooleanToDouble(IExpressionNode.INodeBoolean argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC, IExpressionNode.INodeBoolean argD) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
      this.argD = argD;
    }
    public final IExpressionNode.INodeBoolean argC;
    public final IExpressionNode.INodeBoolean argD;

    public double evaluate() {
      return NodeFuncBooleanBooleanBooleanBooleanToDouble.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate(), this.argD.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncBooleanBooleanBooleanBooleanToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncBooleanBooleanBooleanBooleanToDouble(a, b, c, d), (a, b, c, d) -> new FuncBooleanBooleanBooleanBooleanToDouble(a, b, c, d));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncBooleanBooleanBooleanBooleanToDouble(a, b, c, d), (a, b, c, d) -> NodeConstantDouble.of(NodeFuncBooleanBooleanBooleanBooleanToDouble.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate(), d.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncBooleanBooleanBooleanBooleanToDouble.this.canInline) {
        if (NodeFuncBooleanBooleanBooleanBooleanToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncBooleanBooleanBooleanBooleanToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD });
    }

    public String toString() {
      return NodeFuncBooleanBooleanBooleanBooleanToDouble.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString(), this.argD.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncBooleanBooleanBooleanBooleanToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC, this.argD });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncBooleanBooleanBooleanBooleanToDouble other = (FuncBooleanBooleanBooleanBooleanToDouble)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC) &&
        Objects.equals(this.argD, other.argD));
    }
  }
}
