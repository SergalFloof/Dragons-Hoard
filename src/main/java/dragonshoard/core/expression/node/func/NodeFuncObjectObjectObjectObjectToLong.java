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

public class NodeFuncObjectObjectObjectObjectToLong<A, B, C, D>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncObjectObjectObjectObjectToLong<A, B, C, D> function;
  private final StringFunctionPenta stringFunction;
  private final Class<A> argTypeA;
  private final Class<B> argTypeB;
  private final Class<C> argTypeC;
  private final Class<D> argTypeD;

  public NodeFuncObjectObjectObjectObjectToLong(String name, Class<A> argTypeA, Class<B> argTypeB, Class<C> argTypeC, Class<D> argTypeD, IFuncObjectObjectObjectObjectToLong<A, B, C, D> function) {
    this(argTypeA, argTypeB, argTypeC, argTypeD, function, (a, b, c, d) -> "[ " + NodeTypes.getName(argTypeA) + ", " + NodeTypes.getName(argTypeB) + ", " + NodeTypes.getName(argTypeC) + ", " + NodeTypes.getName(argTypeD) + " -> long ] " + name + "(" + a + ", " + b + ", " + c + ", " + d + ")");
  }

  public NodeFuncObjectObjectObjectObjectToLong(Class<A> argTypeA, Class<B> argTypeB, Class<C> argTypeC, Class<D> argTypeD, IFuncObjectObjectObjectObjectToLong<A, B, C, D> function, StringFunctionPenta stringFunction) {
    this.argTypeA = argTypeA;
    this.argTypeB = argTypeB;
    this.argTypeC = argTypeC;
    this.argTypeD = argTypeD;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}", "{D}");
  }

  public NodeFuncObjectObjectObjectObjectToLong<A, B, C, D> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeObject<D> d = stack.popObject(this.argTypeD);
    IExpressionNode.INodeObject<C> c = stack.popObject(this.argTypeC);
    IExpressionNode.INodeObject<B> b = stack.popObject(this.argTypeB);
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b, c, d);
  }
  @FunctionalInterface
  public static interface IFuncObjectObjectObjectObjectToLong<A, B, C, D> {
    long apply(A param1A, B param1B, C param1C, D param1D); }
  public FuncObjectObjectObjectObjectToLong create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeObject<B> argB, IExpressionNode.INodeObject<C> argC, IExpressionNode.INodeObject<D> argD) {
    return new FuncObjectObjectObjectObjectToLong(argA, argB, argC, argD);
  }

  public class FuncObjectObjectObjectObjectToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeObject<A> argA;
    public final IExpressionNode.INodeObject<B> argB;

    public FuncObjectObjectObjectObjectToLong(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeObject<B> argB, IExpressionNode.INodeObject<C> argC, IExpressionNode.INodeObject<D> argD) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
      this.argD = argD;
    }
    public final IExpressionNode.INodeObject<C> argC;
    public final IExpressionNode.INodeObject<D> argD;

    public long evaluate() {
      return NodeFuncObjectObjectObjectObjectToLong.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate(), this.argD.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncObjectObjectObjectObjectToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncObjectObjectObjectObjectToLong(a, b, c, d), (a, b, c, d) -> new FuncObjectObjectObjectObjectToLong(a, b, c, d));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncObjectObjectObjectObjectToLong(a, b, c, d), (a, b, c, d) -> NodeConstantLong.of(NodeFuncObjectObjectObjectObjectToLong.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate(), d.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectObjectObjectObjectToLong.this.canInline) {
        if (NodeFuncObjectObjectObjectObjectToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectObjectObjectObjectToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD });
    }

    public String toString() {
      return NodeFuncObjectObjectObjectObjectToLong.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString(), this.argD.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectObjectObjectObjectToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC, this.argD });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectObjectObjectObjectToLong other = (FuncObjectObjectObjectObjectToLong)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC) &&
        Objects.equals(this.argD, other.argD));
    }
  }
}
