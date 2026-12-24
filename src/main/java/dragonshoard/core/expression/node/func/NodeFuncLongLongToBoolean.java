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

public class NodeFuncLongLongToBoolean
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncLongLongToBoolean function;
  private final StringFunctionTri stringFunction;

  public NodeFuncLongLongToBoolean(String name, IFuncLongLongToBoolean function) {
    this(function, (a, b) -> "[ long, long -> boolean ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncLongLongToBoolean(IFuncLongLongToBoolean function, StringFunctionTri stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncLongLongToBoolean setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong b = stack.popLong();
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncLongLongToBoolean {
    boolean apply(long param1Long1, long param1Long2); }
  public FuncLongLongToBoolean create(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB) {
    return new FuncLongLongToBoolean(argA, argB);
  }

  public class FuncLongLongToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncLongLongToBoolean(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeLong argA;
    public final IExpressionNode.INodeLong argB;

    public boolean evaluate() {
      return NodeFuncLongLongToBoolean.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncLongLongToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncLongLongToBoolean(a, b), (a, b) -> new FuncLongLongToBoolean(a, b));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncLongLongToBoolean(a, b), (a, b) -> NodeConstantBoolean.of(NodeFuncLongLongToBoolean.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongLongToBoolean.this.canInline) {
        if (NodeFuncLongLongToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongLongToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncLongLongToBoolean.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongLongToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongLongToBoolean other = (FuncLongLongToBoolean)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
