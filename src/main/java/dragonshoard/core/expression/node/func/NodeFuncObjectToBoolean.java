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

public class NodeFuncObjectToBoolean<A>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncObjectToBoolean<A> function;
  private final StringFunctionBi stringFunction;
  private final Class<A> argTypeA;

  public NodeFuncObjectToBoolean(String name, Class<A> argTypeA, IFuncObjectToBoolean<A> function) {
    this(argTypeA, function, a -> "[ " + NodeTypes.getName(argTypeA) + " -> boolean ] " + name + "(" + a + ")");
  }

  public NodeFuncObjectToBoolean(Class<A> argTypeA, IFuncObjectToBoolean<A> function, StringFunctionBi stringFunction) {
    this.argTypeA = argTypeA;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncObjectToBoolean<A> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncObjectToBoolean<A> {
    boolean apply(A param1A); }
  public FuncObjectToBoolean create(IExpressionNode.INodeObject<A> argA) {
    return new FuncObjectToBoolean(argA);
  }

  public class FuncObjectToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncObjectToBoolean(IExpressionNode.INodeObject<A> argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeObject<A> argA;

    public boolean evaluate() {
      return NodeFuncObjectToBoolean.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncObjectToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncObjectToBoolean(a), a -> new FuncObjectToBoolean(a));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncObjectToBoolean(a), a -> NodeConstantBoolean.of(NodeFuncObjectToBoolean.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectToBoolean.this.canInline) {
        if (NodeFuncObjectToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncObjectToBoolean.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectToBoolean other = (FuncObjectToBoolean)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
