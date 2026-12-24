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

public class NodeFuncLongLongToDouble
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncLongLongToDouble function;
  private final StringFunctionTri stringFunction;

  public NodeFuncLongLongToDouble(String name, IFuncLongLongToDouble function) {
    this(function, (a, b) -> "[ long, long -> double ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncLongLongToDouble(IFuncLongLongToDouble function, StringFunctionTri stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncLongLongToDouble setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong b = stack.popLong();
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncLongLongToDouble {
    double apply(long param1Long1, long param1Long2); }
  public FuncLongLongToDouble create(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB) {
    return new FuncLongLongToDouble(argA, argB);
  }

  public class FuncLongLongToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncLongLongToDouble(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeLong argA;
    public final IExpressionNode.INodeLong argB;

    public double evaluate() {
      return NodeFuncLongLongToDouble.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncLongLongToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncLongLongToDouble(a, b), (a, b) -> new FuncLongLongToDouble(a, b));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncLongLongToDouble(a, b), (a, b) -> NodeConstantDouble.of(NodeFuncLongLongToDouble.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongLongToDouble.this.canInline) {
        if (NodeFuncLongLongToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongLongToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncLongLongToDouble.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongLongToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongLongToDouble other = (FuncLongLongToDouble)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
