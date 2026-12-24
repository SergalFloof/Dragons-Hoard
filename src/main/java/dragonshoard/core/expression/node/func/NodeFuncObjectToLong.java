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

public class NodeFuncObjectToLong<A>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncObjectToLong<A> function;
  private final StringFunctionBi stringFunction;
  private final Class<A> argTypeA;

  public NodeFuncObjectToLong(String name, Class<A> argTypeA, IFuncObjectToLong<A> function) {
    this(argTypeA, function, a -> "[ " + NodeTypes.getName(argTypeA) + " -> long ] " + name + "(" + a + ")");
  }

  public NodeFuncObjectToLong(Class<A> argTypeA, IFuncObjectToLong<A> function, StringFunctionBi stringFunction) {
    this.argTypeA = argTypeA;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncObjectToLong<A> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncObjectToLong<A> {
    long apply(A param1A); }
  public FuncObjectToLong create(IExpressionNode.INodeObject<A> argA) {
    return new FuncObjectToLong(argA);
  }

  public class FuncObjectToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncObjectToLong(IExpressionNode.INodeObject<A> argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeObject<A> argA;

    public long evaluate() {
      return NodeFuncObjectToLong.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncObjectToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncObjectToLong(a), a -> new FuncObjectToLong(a));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncObjectToLong(a), a -> NodeConstantLong.of(NodeFuncObjectToLong.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectToLong.this.canInline) {
        if (NodeFuncObjectToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncObjectToLong.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectToLong other = (FuncObjectToLong)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
