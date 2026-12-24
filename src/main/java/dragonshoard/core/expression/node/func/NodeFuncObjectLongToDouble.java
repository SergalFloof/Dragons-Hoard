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

public class NodeFuncObjectLongToDouble<A>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncObjectLongToDouble<A> function;
  private final StringFunctionTri stringFunction;
  private final Class<A> argTypeA;

  public NodeFuncObjectLongToDouble(String name, Class<A> argTypeA, IFuncObjectLongToDouble<A> function) {
    this(argTypeA, function, (a, b) -> "[ " + NodeTypes.getName(argTypeA) + ", long -> double ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncObjectLongToDouble(Class<A> argTypeA, IFuncObjectLongToDouble<A> function, StringFunctionTri stringFunction) {
    this.argTypeA = argTypeA;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncObjectLongToDouble<A> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong b = stack.popLong();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncObjectLongToDouble<A> {
    double apply(A param1A, long param1Long); }
  public FuncObjectLongToDouble create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeLong argB) {
    return new FuncObjectLongToDouble(argA, argB);
  }

  public class FuncObjectLongToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncObjectLongToDouble(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeLong argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeObject<A> argA;
    public final IExpressionNode.INodeLong argB;

    public double evaluate() {
      return NodeFuncObjectLongToDouble.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncObjectLongToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectLongToDouble(a, b), (a, b) -> new FuncObjectLongToDouble(a, b));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectLongToDouble(a, b), (a, b) -> NodeConstantDouble.of(NodeFuncObjectLongToDouble.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectLongToDouble.this.canInline) {
        if (NodeFuncObjectLongToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectLongToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncObjectLongToDouble.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectLongToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectLongToDouble other = (FuncObjectLongToDouble)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
