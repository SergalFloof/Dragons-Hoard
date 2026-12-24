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

public class NodeFuncObjectObjectToDouble<A, B>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncDouble
{
  public final IFuncObjectObjectToDouble<A, B> function;
  private final StringFunctionTri stringFunction;
  private final Class<A> argTypeA;
  private final Class<B> argTypeB;

  public NodeFuncObjectObjectToDouble(String name, Class<A> argTypeA, Class<B> argTypeB, IFuncObjectObjectToDouble<A, B> function) {
    this(argTypeA, argTypeB, function, (a, b) -> "[ " + NodeTypes.getName(argTypeA) + ", " + NodeTypes.getName(argTypeB) + " -> double ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncObjectObjectToDouble(Class<A> argTypeA, Class<B> argTypeB, IFuncObjectObjectToDouble<A, B> function, StringFunctionTri stringFunction) {
    this.argTypeA = argTypeA;
    this.argTypeB = argTypeB;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncObjectObjectToDouble<A, B> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeObject<B> b = stack.popObject(this.argTypeB);
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncObjectObjectToDouble<A, B> {
    double apply(A param1A, B param1B); }
  public FuncObjectObjectToDouble create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeObject<B> argB) {
    return new FuncObjectObjectToDouble(argA, argB);
  }

  public class FuncObjectObjectToDouble
    implements IExpressionNode.INodeDouble, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncObjectObjectToDouble(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeObject<B> argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeObject<A> argA;
    public final IExpressionNode.INodeObject<B> argB;

    public double evaluate() {
      return NodeFuncObjectObjectToDouble.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeDouble inline() {
      if (!NodeFuncObjectObjectToDouble.this.canInline)
      {
        return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectObjectToDouble(a, b), (a, b) -> new FuncObjectObjectToDouble(a, b));
      }

      return (IExpressionNode.INodeDouble)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectObjectToDouble(a, b), (a, b) -> NodeConstantDouble.of(NodeFuncObjectObjectToDouble.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectObjectToDouble.this.canInline) {
        if (NodeFuncObjectObjectToDouble.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectObjectToDouble.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncObjectObjectToDouble.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectObjectToDouble.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectObjectToDouble other = (FuncObjectObjectToDouble)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
