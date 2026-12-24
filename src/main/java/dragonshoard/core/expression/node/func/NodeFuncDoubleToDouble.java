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

public class NodeFuncDoubleToDouble
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncDoubleToDouble function;
  private final StringFunctionBi stringFunction;

  public NodeFuncDoubleToDouble(String name, IFuncDoubleToDouble function) {
    this(function, a -> "[ double -> double ] " + name + "(" + a + ")");
  }

  public NodeFuncDoubleToDouble(IFuncDoubleToDouble function, StringFunctionBi stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncDoubleToDouble setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble a = stack.popDouble();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncDoubleToDouble {
    double apply(double param1Double); }
  public FuncDoubleToDouble create(IExpressionNode.INodeDouble argA) {
    return new FuncDoubleToDouble(argA);
  }

  public class FuncDoubleToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncDoubleToDouble(IExpressionNode.INodeDouble argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeDouble argA;

    public double evaluate() {
      return NodeFuncDoubleToDouble.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncDoubleToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncDoubleToDouble(a), a -> new FuncDoubleToDouble(a));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncDoubleToDouble(a), a -> NodeConstantDouble.of(NodeFuncDoubleToDouble.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncDoubleToDouble.this.canInline) {
        if (NodeFuncDoubleToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncDoubleToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncDoubleToDouble.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncDoubleToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncDoubleToDouble other = (FuncDoubleToDouble)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
