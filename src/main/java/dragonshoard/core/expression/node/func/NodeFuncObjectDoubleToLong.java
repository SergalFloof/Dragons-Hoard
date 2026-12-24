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

public class NodeFuncObjectDoubleToLong<A>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncObjectDoubleToLong<A> function;
  private final StringFunctionTri stringFunction;
  private final Class<A> argTypeA;

  public NodeFuncObjectDoubleToLong(String name, Class<A> argTypeA, IFuncObjectDoubleToLong<A> function) {
    this(argTypeA, function, (a, b) -> "[ " + NodeTypes.getName(argTypeA) + ", double -> long ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncObjectDoubleToLong(Class<A> argTypeA, IFuncObjectDoubleToLong<A> function, StringFunctionTri stringFunction) {
    this.argTypeA = argTypeA;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncObjectDoubleToLong<A> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble b = stack.popDouble();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncObjectDoubleToLong<A> {
    long apply(A param1A, double param1Double); }
  public FuncObjectDoubleToLong create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeDouble argB) {
    return new FuncObjectDoubleToLong(argA, argB);
  }

  public class FuncObjectDoubleToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncObjectDoubleToLong(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeDouble argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeObject<A> argA;
    public final IExpressionNode.INodeDouble argB;

    public long evaluate() {
      return NodeFuncObjectDoubleToLong.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncObjectDoubleToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectDoubleToLong(a, b), (a, b) -> new FuncObjectDoubleToLong(a, b));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectDoubleToLong(a, b), (a, b) -> NodeConstantLong.of(NodeFuncObjectDoubleToLong.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectDoubleToLong.this.canInline) {
        if (NodeFuncObjectDoubleToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectDoubleToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncObjectDoubleToLong.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectDoubleToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectDoubleToLong other = (FuncObjectDoubleToLong)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
