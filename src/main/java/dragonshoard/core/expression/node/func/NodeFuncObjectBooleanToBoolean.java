package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeTypes;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;
import java.util.Objects;

public class NodeFuncObjectBooleanToBoolean<A>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncObjectBooleanToBoolean<A> function;
  private final StringFunctionTri stringFunction;
  private final Class<A> argTypeA;

  public NodeFuncObjectBooleanToBoolean(String name, Class<A> argTypeA, IFuncObjectBooleanToBoolean<A> function) {
    this(argTypeA, function, (a, b) -> "[ " + NodeTypes.getName(argTypeA) + ", boolean -> boolean ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncObjectBooleanToBoolean(Class<A> argTypeA, IFuncObjectBooleanToBoolean<A> function, StringFunctionTri stringFunction) {
    this.argTypeA = argTypeA;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncObjectBooleanToBoolean<A> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean b = stack.popBoolean();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncObjectBooleanToBoolean<A> {
    boolean apply(A param1A, boolean param1Boolean); }
  public FuncObjectBooleanToBoolean create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeBoolean argB) {
    return new FuncObjectBooleanToBoolean(argA, argB);
  }

  public class FuncObjectBooleanToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncObjectBooleanToBoolean(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeBoolean argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeObject<A> argA;
    public final IExpressionNode.INodeBoolean argB;

    public boolean evaluate() {
      return NodeFuncObjectBooleanToBoolean.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncObjectBooleanToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectBooleanToBoolean(a, b), (a, b) -> new FuncObjectBooleanToBoolean(a, b));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectBooleanToBoolean(a, b), (a, b) -> NodeConstantBoolean.of(NodeFuncObjectBooleanToBoolean.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectBooleanToBoolean.this.canInline) {
        if (NodeFuncObjectBooleanToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectBooleanToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncObjectBooleanToBoolean.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectBooleanToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectBooleanToBoolean other = (FuncObjectBooleanToBoolean)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
