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

public class NodeFuncLongLongLongToLong
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncLongLongLongToLong function;
  private final StringFunctionQuad stringFunction;

  public NodeFuncLongLongLongToLong(String name, IFuncLongLongLongToLong function) {
    this(function, (a, b, c) -> "[ long, long, long -> long ] " + name + "(" + a + ", " + b + ", " + c + ")");
  }

  public NodeFuncLongLongLongToLong(IFuncLongLongLongToLong function, StringFunctionQuad stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}");
  }

  public NodeFuncLongLongLongToLong setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong c = stack.popLong();
    IExpressionNode.INodeLong b = stack.popLong();
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a, b, c);
  }
  @FunctionalInterface
  public static interface IFuncLongLongLongToLong {
    long apply(long param1Long1, long param1Long2, long param1Long3); }
  public FuncLongLongLongToLong create(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeLong argC) {
    return new FuncLongLongLongToLong(argA, argB, argC);
  }

  public class FuncLongLongLongToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeLong argA;

    public FuncLongLongLongToLong(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeLong argC) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
    }
    public final IExpressionNode.INodeLong argB;
    public final IExpressionNode.INodeLong argC;

    public long evaluate() {
      return NodeFuncLongLongLongToLong.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncLongLongLongToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncLongLongLongToLong(a, b, c), (a, b, c) -> new FuncLongLongLongToLong(a, b, c));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncLongLongLongToLong(a, b, c), (a, b, c) -> NodeConstantLong.of(NodeFuncLongLongLongToLong.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongLongLongToLong.this.canInline) {
        if (NodeFuncLongLongLongToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongLongLongToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC });
    }

    public String toString() {
      return NodeFuncLongLongLongToLong.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongLongLongToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongLongLongToLong other = (FuncLongLongLongToLong)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC));
    }
  }
}
