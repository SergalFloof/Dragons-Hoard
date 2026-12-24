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

public class NodeFuncObjectObjectToBoolean<A, B>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncObjectObjectToBoolean<A, B> function;
  private final StringFunctionTri stringFunction;
  private final Class<A> argTypeA;
  private final Class<B> argTypeB;

  public NodeFuncObjectObjectToBoolean(String name, Class<A> argTypeA, Class<B> argTypeB, IFuncObjectObjectToBoolean<A, B> function) {
    this(argTypeA, argTypeB, function, (a, b) -> "[ " + NodeTypes.getName(argTypeA) + ", " + NodeTypes.getName(argTypeB) + " -> boolean ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncObjectObjectToBoolean(Class<A> argTypeA, Class<B> argTypeB, IFuncObjectObjectToBoolean<A, B> function, StringFunctionTri stringFunction) {
    this.argTypeA = argTypeA;
    this.argTypeB = argTypeB;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncObjectObjectToBoolean<A, B> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeObject<B> b = stack.popObject(this.argTypeB);
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncObjectObjectToBoolean<A, B> {
    boolean apply(A param1A, B param1B); }
  public FuncObjectObjectToBoolean create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeObject<B> argB) {
    return new FuncObjectObjectToBoolean(argA, argB);
  }

  public class FuncObjectObjectToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncObjectObjectToBoolean(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeObject<B> argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeObject<A> argA;
    public final IExpressionNode.INodeObject<B> argB;

    public boolean evaluate() {
      return NodeFuncObjectObjectToBoolean.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncObjectObjectToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectObjectToBoolean(a, b), (a, b) -> new FuncObjectObjectToBoolean(a, b));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectObjectToBoolean(a, b), (a, b) -> NodeConstantBoolean.of(NodeFuncObjectObjectToBoolean.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectObjectToBoolean.this.canInline) {
        if (NodeFuncObjectObjectToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectObjectToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncObjectObjectToBoolean.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectObjectToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectObjectToBoolean other = (FuncObjectObjectToBoolean)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
