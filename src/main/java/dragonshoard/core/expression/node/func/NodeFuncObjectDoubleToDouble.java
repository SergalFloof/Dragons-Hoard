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

public class NodeFuncObjectDoubleToDouble<A>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncObjectDoubleToDouble<A> function;
  private final StringFunctionTri stringFunction;
  private final Class<A> argTypeA;

  public NodeFuncObjectDoubleToDouble(String name, Class<A> argTypeA, IFuncObjectDoubleToDouble<A> function) {
    this(argTypeA, function, (a, b) -> "[ " + NodeTypes.getName(argTypeA) + ", double -> double ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncObjectDoubleToDouble(Class<A> argTypeA, IFuncObjectDoubleToDouble<A> function, StringFunctionTri stringFunction) {
    this.argTypeA = argTypeA;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncObjectDoubleToDouble<A> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble b = stack.popDouble();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncObjectDoubleToDouble<A> {
    double apply(A param1A, double param1Double); }
  public FuncObjectDoubleToDouble create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeDouble argB) {
    return new FuncObjectDoubleToDouble(argA, argB);
  }

  public class FuncObjectDoubleToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncObjectDoubleToDouble(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeDouble argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeObject<A> argA;
    public final IExpressionNode.INodeDouble argB;

    public double evaluate() {
      return NodeFuncObjectDoubleToDouble.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncObjectDoubleToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectDoubleToDouble(a, b), (a, b) -> new FuncObjectDoubleToDouble(a, b));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectDoubleToDouble(a, b), (a, b) -> NodeConstantDouble.of(NodeFuncObjectDoubleToDouble.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectDoubleToDouble.this.canInline) {
        if (NodeFuncObjectDoubleToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectDoubleToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncObjectDoubleToDouble.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectDoubleToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectDoubleToDouble other = (FuncObjectDoubleToDouble)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
