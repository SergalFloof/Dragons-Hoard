package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeTypes;
import dragonshoard.core.expression.node.value.NodeConstantLong;
import java.util.Objects;

public class NodeFuncObjectObjectObjectToLong<A, B, C>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncObjectObjectObjectToLong<A, B, C> function;
  private final StringFunctionQuad stringFunction;
  private final Class<A> argTypeA;
  private final Class<B> argTypeB;
  private final Class<C> argTypeC;

  public NodeFuncObjectObjectObjectToLong(String name, Class<A> argTypeA, Class<B> argTypeB, Class<C> argTypeC, IFuncObjectObjectObjectToLong<A, B, C> function) {
    this(argTypeA, argTypeB, argTypeC, function, (a, b, c) -> "[ " + NodeTypes.getName(argTypeA) + ", " + NodeTypes.getName(argTypeB) + ", " + NodeTypes.getName(argTypeC) + " -> long ] " + name + "(" + a + ", " + b + ", " + c + ")");
  }

  public NodeFuncObjectObjectObjectToLong(Class<A> argTypeA, Class<B> argTypeB, Class<C> argTypeC, IFuncObjectObjectObjectToLong<A, B, C> function, StringFunctionQuad stringFunction) {
    this.argTypeA = argTypeA;
    this.argTypeB = argTypeB;
    this.argTypeC = argTypeC;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}");
  }

  public NodeFuncObjectObjectObjectToLong<A, B, C> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeObject<C> c = stack.popObject(this.argTypeC);
    IExpressionNode.INodeObject<B> b = stack.popObject(this.argTypeB);
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b, c);
  }
  @FunctionalInterface
  public static interface IFuncObjectObjectObjectToLong<A, B, C> {
    long apply(A param1A, B param1B, C param1C); }
  public FuncObjectObjectObjectToLong create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeObject<B> argB, IExpressionNode.INodeObject<C> argC) {
    return new FuncObjectObjectObjectToLong(argA, argB, argC);
  }

  public class FuncObjectObjectObjectToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeObject<A> argA;

    public FuncObjectObjectObjectToLong(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeObject<B> argB, IExpressionNode.INodeObject<C> argC) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
    }
    public final IExpressionNode.INodeObject<B> argB;
    public final IExpressionNode.INodeObject<C> argC;

    public long evaluate() {
      return NodeFuncObjectObjectObjectToLong.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncObjectObjectObjectToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectObjectObjectToLong(a, b, c), (a, b, c) -> new FuncObjectObjectObjectToLong(a, b, c));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectObjectObjectToLong(a, b, c), (a, b, c) -> NodeConstantLong.of(NodeFuncObjectObjectObjectToLong.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectObjectObjectToLong.this.canInline) {
        if (NodeFuncObjectObjectObjectToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectObjectObjectToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC });
    }

    public String toString() {
      return NodeFuncObjectObjectObjectToLong.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectObjectObjectToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectObjectObjectToLong other = (FuncObjectObjectObjectToLong)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC));
    }
  }
}
