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

public class NodeFuncLongLongLongLongToLong
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncLongLongLongLongToLong function;
  private final StringFunctionPenta stringFunction;

  public NodeFuncLongLongLongLongToLong(String name, IFuncLongLongLongLongToLong function) {
    this(function, (a, b, c, d) -> "[ long, long, long, long -> long ] " + name + "(" + a + ", " + b + ", " + c + ", " + d + ")");
  }

  public NodeFuncLongLongLongLongToLong(IFuncLongLongLongLongToLong function, StringFunctionPenta stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}", "{D}");
  }

  public NodeFuncLongLongLongLongToLong setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong d = stack.popLong();
    IExpressionNode.INodeLong c = stack.popLong();
    IExpressionNode.INodeLong b = stack.popLong();
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a, b, c, d);
  }
  @FunctionalInterface
  public static interface IFuncLongLongLongLongToLong {
    long apply(long param1Long1, long param1Long2, long param1Long3, long param1Long4); }
  public FuncLongLongLongLongToLong create(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeLong argC, IExpressionNode.INodeLong argD) {
    return new FuncLongLongLongLongToLong(argA, argB, argC, argD);
  }

  public class FuncLongLongLongLongToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeLong argA;
    public final IExpressionNode.INodeLong argB;

    public FuncLongLongLongLongToLong(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeLong argC, IExpressionNode.INodeLong argD) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
      this.argD = argD;
    }
    public final IExpressionNode.INodeLong argC;
    public final IExpressionNode.INodeLong argD;

    public long evaluate() {
      return NodeFuncLongLongLongLongToLong.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate(), this.argD.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncLongLongLongLongToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncLongLongLongLongToLong(a, b, c, d), (a, b, c, d) -> new FuncLongLongLongLongToLong(a, b, c, d));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncLongLongLongLongToLong(a, b, c, d), (a, b, c, d) -> NodeConstantLong.of(NodeFuncLongLongLongLongToLong.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate(), d.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongLongLongLongToLong.this.canInline) {
        if (NodeFuncLongLongLongLongToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongLongLongLongToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD });
    }

    public String toString() {
      return NodeFuncLongLongLongLongToLong.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString(), this.argD.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongLongLongLongToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC, this.argD });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongLongLongLongToLong other = (FuncLongLongLongLongToLong)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC) &&
        Objects.equals(this.argD, other.argD));
    }
  }
}
