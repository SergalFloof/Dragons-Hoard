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

public class NodeFuncLongLongToLong
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncLongLongToLong function;
  private final StringFunctionTri stringFunction;

  public NodeFuncLongLongToLong(String name, IFuncLongLongToLong function) {
    this(function, (a, b) -> "[ long, long -> long ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncLongLongToLong(IFuncLongLongToLong function, StringFunctionTri stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncLongLongToLong setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong b = stack.popLong();
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncLongLongToLong {
    long apply(long param1Long1, long param1Long2); }
  public FuncLongLongToLong create(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB) {
    return new FuncLongLongToLong(argA, argB);
  }

  public class FuncLongLongToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncLongLongToLong(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeLong argA;
    public final IExpressionNode.INodeLong argB;

    public long evaluate() {
      return NodeFuncLongLongToLong.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncLongLongToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncLongLongToLong(a, b), (a, b) -> new FuncLongLongToLong(a, b));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncLongLongToLong(a, b), (a, b) -> NodeConstantLong.of(NodeFuncLongLongToLong.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongLongToLong.this.canInline) {
        if (NodeFuncLongLongToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongLongToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncLongLongToLong.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongLongToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongLongToLong other = (FuncLongLongToLong)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
