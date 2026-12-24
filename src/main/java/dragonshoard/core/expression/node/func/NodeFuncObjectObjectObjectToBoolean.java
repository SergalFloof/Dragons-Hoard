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

public class NodeFuncObjectObjectObjectToBoolean<A, B, C>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncObjectObjectObjectToBoolean<A, B, C> function;
  private final StringFunctionQuad stringFunction;
  private final Class<A> argTypeA;
  private final Class<B> argTypeB;
  private final Class<C> argTypeC;

  public NodeFuncObjectObjectObjectToBoolean(String name, Class<A> argTypeA, Class<B> argTypeB, Class<C> argTypeC, IFuncObjectObjectObjectToBoolean<A, B, C> function) {
    this(argTypeA, argTypeB, argTypeC, function, (a, b, c) -> "[ " + NodeTypes.getName(argTypeA) + ", " + NodeTypes.getName(argTypeB) + ", " + NodeTypes.getName(argTypeC) + " -> boolean ] " + name + "(" + a + ", " + b + ", " + c + ")");
  }

  public NodeFuncObjectObjectObjectToBoolean(Class<A> argTypeA, Class<B> argTypeB, Class<C> argTypeC, IFuncObjectObjectObjectToBoolean<A, B, C> function, StringFunctionQuad stringFunction) {
    this.argTypeA = argTypeA;
    this.argTypeB = argTypeB;
    this.argTypeC = argTypeC;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}");
  }

  public NodeFuncObjectObjectObjectToBoolean<A, B, C> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeObject<C> c = stack.popObject(this.argTypeC);
    IExpressionNode.INodeObject<B> b = stack.popObject(this.argTypeB);
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b, c);
  }
  @FunctionalInterface
  public static interface IFuncObjectObjectObjectToBoolean<A, B, C> {
    boolean apply(A param1A, B param1B, C param1C); }
  public FuncObjectObjectObjectToBoolean create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeObject<B> argB, IExpressionNode.INodeObject<C> argC) {
    return new FuncObjectObjectObjectToBoolean(argA, argB, argC);
  }

  public class FuncObjectObjectObjectToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeObject<A> argA;

    public FuncObjectObjectObjectToBoolean(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeObject<B> argB, IExpressionNode.INodeObject<C> argC) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
    }
    public final IExpressionNode.INodeObject<B> argB;
    public final IExpressionNode.INodeObject<C> argC;

    public boolean evaluate() {
      return NodeFuncObjectObjectObjectToBoolean.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncObjectObjectObjectToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectObjectObjectToBoolean(a, b, c), (a, b, c) -> new FuncObjectObjectObjectToBoolean(a, b, c));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectObjectObjectToBoolean(a, b, c), (a, b, c) -> NodeConstantBoolean.of(NodeFuncObjectObjectObjectToBoolean.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectObjectObjectToBoolean.this.canInline) {
        if (NodeFuncObjectObjectObjectToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectObjectObjectToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC });
    }

    public String toString() {
      return NodeFuncObjectObjectObjectToBoolean.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectObjectObjectToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectObjectObjectToBoolean other = (FuncObjectObjectObjectToBoolean)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC));
    }
  }
}
