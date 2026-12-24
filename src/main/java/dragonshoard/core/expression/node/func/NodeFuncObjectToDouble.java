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

public class NodeFuncObjectToDouble<A>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncObjectToDouble<A> function;
  private final StringFunctionBi stringFunction;
  private final Class<A> argTypeA;

  public NodeFuncObjectToDouble(String name, Class<A> argTypeA, IFuncObjectToDouble<A> function) {
    this(argTypeA, function, a -> "[ " + NodeTypes.getName(argTypeA) + " -> double ] " + name + "(" + a + ")");
  }

  public NodeFuncObjectToDouble(Class<A> argTypeA, IFuncObjectToDouble<A> function, StringFunctionBi stringFunction) {
    this.argTypeA = argTypeA;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncObjectToDouble<A> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncObjectToDouble<A> {
    double apply(A param1A); }
  public FuncObjectToDouble create(IExpressionNode.INodeObject<A> argA) {
    return new FuncObjectToDouble(argA);
  }

  public class FuncObjectToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncObjectToDouble(IExpressionNode.INodeObject<A> argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeObject<A> argA;

    public double evaluate() {
      return NodeFuncObjectToDouble.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncObjectToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncObjectToDouble(a), a -> new FuncObjectToDouble(a));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncObjectToDouble(a), a -> NodeConstantDouble.of(NodeFuncObjectToDouble.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectToDouble.this.canInline) {
        if (NodeFuncObjectToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncObjectToDouble.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectToDouble other = (FuncObjectToDouble)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
