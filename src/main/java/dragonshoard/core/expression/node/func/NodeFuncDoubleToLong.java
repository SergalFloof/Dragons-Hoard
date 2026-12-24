package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeConstantLong;
import java.util.Objects;

public class NodeFuncDoubleToLong
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncDoubleToLong function;
  private final StringFunctionBi stringFunction;

  public NodeFuncDoubleToLong(String name, IFuncDoubleToLong function) {
    this(function, a -> "[ double -> long ] " + name + "(" + a + ")");
  }

  public NodeFuncDoubleToLong(IFuncDoubleToLong function, StringFunctionBi stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncDoubleToLong setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble a = stack.popDouble();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncDoubleToLong {
    long apply(double param1Double); }
  public FuncDoubleToLong create(IExpressionNode.INodeDouble argA) {
    return new FuncDoubleToLong(argA);
  }

  public class FuncDoubleToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncDoubleToLong(IExpressionNode.INodeDouble argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeDouble argA;

    public long evaluate() {
      return NodeFuncDoubleToLong.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncDoubleToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncDoubleToLong(a), a -> new FuncDoubleToLong(a));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncDoubleToLong(a), a -> NodeConstantLong.of(NodeFuncDoubleToLong.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncDoubleToLong.this.canInline) {
        if (NodeFuncDoubleToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncDoubleToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncDoubleToLong.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncDoubleToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncDoubleToLong other = (FuncDoubleToLong)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
