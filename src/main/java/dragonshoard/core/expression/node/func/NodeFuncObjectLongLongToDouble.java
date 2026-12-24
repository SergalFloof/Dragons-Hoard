package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeTypes;
import dragonshoard.core.expression.node.value.NodeConstantDouble;
import java.util.Objects;

public class NodeFuncObjectLongLongToDouble<A>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncObjectLongLongToDouble<A> function;
  private final StringFunctionQuad stringFunction;
  private final Class<A> argTypeA;

  public NodeFuncObjectLongLongToDouble(String name, Class<A> argTypeA, IFuncObjectLongLongToDouble<A> function) {
    this(argTypeA, function, (a, b, c) -> "[ " + NodeTypes.getName(argTypeA) + ", long, long -> double ] " + name + "(" + a + ", " + b + ", " + c + ")");
  }

  public NodeFuncObjectLongLongToDouble(Class<A> argTypeA, IFuncObjectLongLongToDouble<A> function, StringFunctionQuad stringFunction) {
    this.argTypeA = argTypeA;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}");
  }

  public NodeFuncObjectLongLongToDouble<A> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong c = stack.popLong();
    IExpressionNode.INodeLong b = stack.popLong();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b, c);
  }
  @FunctionalInterface
  public static interface IFuncObjectLongLongToDouble<A> {
    double apply(A param1A, long param1Long1, long param1Long2); }
  public FuncObjectLongLongToDouble create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeLong argC) {
    return new FuncObjectLongLongToDouble(argA, argB, argC);
  }

  public class FuncObjectLongLongToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeObject<A> argA;

    public FuncObjectLongLongToDouble(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeLong argC) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
    }
    public final IExpressionNode.INodeLong argB;
    public final IExpressionNode.INodeLong argC;

    public double evaluate() {
      return NodeFuncObjectLongLongToDouble.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncObjectLongLongToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectLongLongToDouble(a, b, c), (a, b, c) -> new FuncObjectLongLongToDouble(a, b, c));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectLongLongToDouble(a, b, c), (a, b, c) -> NodeConstantDouble.of(NodeFuncObjectLongLongToDouble.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectLongLongToDouble.this.canInline) {
        if (NodeFuncObjectLongLongToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectLongLongToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC });
    }

    public String toString() {
      return NodeFuncObjectLongLongToDouble.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectLongLongToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectLongLongToDouble other = (FuncObjectLongLongToDouble)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC));
    }
  }
}
