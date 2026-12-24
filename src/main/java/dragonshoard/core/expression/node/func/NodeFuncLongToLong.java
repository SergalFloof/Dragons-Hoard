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

public class NodeFuncLongToLong
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncLongToLong function;
  private final StringFunctionBi stringFunction;

  public NodeFuncLongToLong(String name, IFuncLongToLong function) {
    this(function, a -> "[ long -> long ] " + name + "(" + a + ")");
  }

  public NodeFuncLongToLong(IFuncLongToLong function, StringFunctionBi stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncLongToLong setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncLongToLong {
    long apply(long param1Long); }
  public FuncLongToLong create(IExpressionNode.INodeLong argA) {
    return new FuncLongToLong(argA);
  }

  public class FuncLongToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncLongToLong(IExpressionNode.INodeLong argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeLong argA;

    public long evaluate() {
      return NodeFuncLongToLong.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncLongToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncLongToLong(a), a -> new FuncLongToLong(a));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncLongToLong(a), a -> NodeConstantLong.of(NodeFuncLongToLong.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongToLong.this.canInline) {
        if (NodeFuncLongToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncLongToLong.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongToLong other = (FuncLongToLong)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
