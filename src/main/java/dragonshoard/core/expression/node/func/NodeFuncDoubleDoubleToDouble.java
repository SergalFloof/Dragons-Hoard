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

public class NodeFuncDoubleDoubleToDouble
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncDoubleDoubleToDouble function;
  private final StringFunctionTri stringFunction;

  public NodeFuncDoubleDoubleToDouble(String name, IFuncDoubleDoubleToDouble function) {
    this(function, (a, b) -> "[ double, double -> double ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncDoubleDoubleToDouble(IFuncDoubleDoubleToDouble function, StringFunctionTri stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncDoubleDoubleToDouble setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble b = stack.popDouble();
    IExpressionNode.INodeDouble a = stack.popDouble();

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncDoubleDoubleToDouble {
    double apply(double param1Double1, double param1Double2); }
  public FuncDoubleDoubleToDouble create(IExpressionNode.INodeDouble argA, IExpressionNode.INodeDouble argB) {
    return new FuncDoubleDoubleToDouble(argA, argB);
  }

  public class FuncDoubleDoubleToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncDoubleDoubleToDouble(IExpressionNode.INodeDouble argA, IExpressionNode.INodeDouble argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeDouble argA;
    public final IExpressionNode.INodeDouble argB;

    public double evaluate() {
      return NodeFuncDoubleDoubleToDouble.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncDoubleDoubleToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncDoubleDoubleToDouble(a, b), (a, b) -> new FuncDoubleDoubleToDouble(a, b));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncDoubleDoubleToDouble(a, b), (a, b) -> NodeConstantDouble.of(NodeFuncDoubleDoubleToDouble.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncDoubleDoubleToDouble.this.canInline) {
        if (NodeFuncDoubleDoubleToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncDoubleDoubleToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncDoubleDoubleToDouble.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncDoubleDoubleToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncDoubleDoubleToDouble other = (FuncDoubleDoubleToDouble)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
