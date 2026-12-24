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

public class NodeFuncObjectBooleanBooleanToLong<A>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncObjectBooleanBooleanToLong<A> function;
  private final StringFunctionQuad stringFunction;
  private final Class<A> argTypeA;

  public NodeFuncObjectBooleanBooleanToLong(String name, Class<A> argTypeA, IFuncObjectBooleanBooleanToLong<A> function) {
    this(argTypeA, function, (a, b, c) -> "[ " + NodeTypes.getName(argTypeA) + ", boolean, boolean -> long ] " + name + "(" + a + ", " + b + ", " + c + ")");
  }

  public NodeFuncObjectBooleanBooleanToLong(Class<A> argTypeA, IFuncObjectBooleanBooleanToLong<A> function, StringFunctionQuad stringFunction) {
    this.argTypeA = argTypeA;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}");
  }

  public NodeFuncObjectBooleanBooleanToLong<A> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean c = stack.popBoolean();
    IExpressionNode.INodeBoolean b = stack.popBoolean();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b, c);
  }
  @FunctionalInterface
  public static interface IFuncObjectBooleanBooleanToLong<A> {
    long apply(A param1A, boolean param1Boolean1, boolean param1Boolean2); }
  public FuncObjectBooleanBooleanToLong create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC) {
    return new FuncObjectBooleanBooleanToLong(argA, argB, argC);
  }

  public class FuncObjectBooleanBooleanToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeObject<A> argA;

    public FuncObjectBooleanBooleanToLong(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
    }
    public final IExpressionNode.INodeBoolean argB;
    public final IExpressionNode.INodeBoolean argC;

    public long evaluate() {
      return NodeFuncObjectBooleanBooleanToLong.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncObjectBooleanBooleanToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectBooleanBooleanToLong(a, b, c), (a, b, c) -> new FuncObjectBooleanBooleanToLong(a, b, c));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectBooleanBooleanToLong(a, b, c), (a, b, c) -> NodeConstantLong.of(NodeFuncObjectBooleanBooleanToLong.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectBooleanBooleanToLong.this.canInline) {
        if (NodeFuncObjectBooleanBooleanToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectBooleanBooleanToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC });
    }

    public String toString() {
      return NodeFuncObjectBooleanBooleanToLong.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectBooleanBooleanToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectBooleanBooleanToLong other = (FuncObjectBooleanBooleanToLong)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC));
    }
  }
}
