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

public class NodeFuncBooleanToLong
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncBooleanToLong function;
  private final StringFunctionBi stringFunction;

  public NodeFuncBooleanToLong(String name, IFuncBooleanToLong function) {
    this(function, a -> "[ boolean -> long ] " + name + "(" + a + ")");
  }

  public NodeFuncBooleanToLong(IFuncBooleanToLong function, StringFunctionBi stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncBooleanToLong setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean a = stack.popBoolean();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncBooleanToLong {
    long apply(boolean param1Boolean); }
  public FuncBooleanToLong create(IExpressionNode.INodeBoolean argA) {
    return new FuncBooleanToLong(argA);
  }

  public class FuncBooleanToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncBooleanToLong(IExpressionNode.INodeBoolean argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeBoolean argA;

    public long evaluate() {
      return NodeFuncBooleanToLong.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncBooleanToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncBooleanToLong(a), a -> new FuncBooleanToLong(a));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncBooleanToLong(a), a -> NodeConstantLong.of(NodeFuncBooleanToLong.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncBooleanToLong.this.canInline) {
        if (NodeFuncBooleanToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncBooleanToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncBooleanToLong.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncBooleanToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncBooleanToLong other = (FuncBooleanToLong)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
