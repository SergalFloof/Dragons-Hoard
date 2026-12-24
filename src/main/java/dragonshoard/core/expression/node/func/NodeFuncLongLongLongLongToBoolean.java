package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;
import java.util.Objects;

public class NodeFuncLongLongLongLongToBoolean
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncLongLongLongLongToBoolean function;
  private final StringFunctionPenta stringFunction;

  public NodeFuncLongLongLongLongToBoolean(String name, IFuncLongLongLongLongToBoolean function) {
    this(function, (a, b, c, d) -> "[ long, long, long, long -> boolean ] " + name + "(" + a + ", " + b + ", " + c + ", " + d + ")");
  }

  public NodeFuncLongLongLongLongToBoolean(IFuncLongLongLongLongToBoolean function, StringFunctionPenta stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}", "{D}");
  }

  public NodeFuncLongLongLongLongToBoolean setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong d = stack.popLong();
    IExpressionNode.INodeLong c = stack.popLong();
    IExpressionNode.INodeLong b = stack.popLong();
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a, b, c, d);
  }
  @FunctionalInterface
  public static interface IFuncLongLongLongLongToBoolean {
    boolean apply(long param1Long1, long param1Long2, long param1Long3, long param1Long4); }
  public FuncLongLongLongLongToBoolean create(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeLong argC, IExpressionNode.INodeLong argD) {
    return new FuncLongLongLongLongToBoolean(argA, argB, argC, argD);
  }

  public class FuncLongLongLongLongToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeLong argA;
    public final IExpressionNode.INodeLong argB;

    public FuncLongLongLongLongToBoolean(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeLong argC, IExpressionNode.INodeLong argD) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
      this.argD = argD;
    }
    public final IExpressionNode.INodeLong argC;
    public final IExpressionNode.INodeLong argD;

    public boolean evaluate() {
      return NodeFuncLongLongLongLongToBoolean.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate(), this.argD.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncLongLongLongLongToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncLongLongLongLongToBoolean(a, b, c, d), (a, b, c, d) -> new FuncLongLongLongLongToBoolean(a, b, c, d));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncLongLongLongLongToBoolean(a, b, c, d), (a, b, c, d) -> NodeConstantBoolean.of(NodeFuncLongLongLongLongToBoolean.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate(), d.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongLongLongLongToBoolean.this.canInline) {
        if (NodeFuncLongLongLongLongToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongLongLongLongToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD });
    }

    public String toString() {
      return NodeFuncLongLongLongLongToBoolean.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString(), this.argD.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongLongLongLongToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC, this.argD });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongLongLongLongToBoolean other = (FuncLongLongLongLongToBoolean)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC) &&
        Objects.equals(this.argD, other.argD));
    }
  }
}
