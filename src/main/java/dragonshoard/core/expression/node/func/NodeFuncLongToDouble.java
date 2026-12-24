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

public class NodeFuncLongToDouble
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncLongToDouble function;
  private final StringFunctionBi stringFunction;

  public NodeFuncLongToDouble(String name, IFuncLongToDouble function) {
    this(function, a -> "[ long -> double ] " + name + "(" + a + ")");
  }

  public NodeFuncLongToDouble(IFuncLongToDouble function, StringFunctionBi stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncLongToDouble setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncLongToDouble {
    double apply(long param1Long); }
  public FuncLongToDouble create(IExpressionNode.INodeLong argA) {
    return new FuncLongToDouble(argA);
  }

  public class FuncLongToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncLongToDouble(IExpressionNode.INodeLong argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeLong argA;

    public double evaluate() {
      return NodeFuncLongToDouble.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncLongToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncLongToDouble(a), a -> new FuncLongToDouble(a));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncLongToDouble(a), a -> NodeConstantDouble.of(NodeFuncLongToDouble.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongToDouble.this.canInline) {
        if (NodeFuncLongToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncLongToDouble.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongToDouble other = (FuncLongToDouble)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
