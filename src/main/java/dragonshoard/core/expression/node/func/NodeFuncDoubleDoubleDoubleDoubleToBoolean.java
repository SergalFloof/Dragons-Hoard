package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;
import java.util.Objects;

public class NodeFuncDoubleDoubleDoubleDoubleToBoolean
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncDoubleDoubleDoubleDoubleToBoolean function;
  private final StringFunctionPenta stringFunction;

  public NodeFuncDoubleDoubleDoubleDoubleToBoolean(String name, IFuncDoubleDoubleDoubleDoubleToBoolean function) {
    this(function, (a, b, c, d) -> "[ double, double, double, double -> boolean ] " + name + "(" + a + ", " + b + ", " + c + ", " + d + ")");
  }

  public NodeFuncDoubleDoubleDoubleDoubleToBoolean(IFuncDoubleDoubleDoubleDoubleToBoolean function, StringFunctionPenta stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}", "{D}");
  }

  public NodeFuncDoubleDoubleDoubleDoubleToBoolean setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble d = stack.popDouble();
    IExpressionNode.INodeDouble c = stack.popDouble();
    IExpressionNode.INodeDouble b = stack.popDouble();
    IExpressionNode.INodeDouble a = stack.popDouble();

    return create(a, b, c, d);
  }
  @FunctionalInterface
  public static interface IFuncDoubleDoubleDoubleDoubleToBoolean {
    boolean apply(double param1Double1, double param1Double2, double param1Double3, double param1Double4); }
  public FuncDoubleDoubleDoubleDoubleToBoolean create(IExpressionNode.INodeDouble argA, IExpressionNode.INodeDouble argB, IExpressionNode.INodeDouble argC, IExpressionNode.INodeDouble argD) {
    return new FuncDoubleDoubleDoubleDoubleToBoolean(argA, argB, argC, argD);
  }

  public class FuncDoubleDoubleDoubleDoubleToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeDouble argA;
    public final IExpressionNode.INodeDouble argB;

    public FuncDoubleDoubleDoubleDoubleToBoolean(IExpressionNode.INodeDouble argA, IExpressionNode.INodeDouble argB, IExpressionNode.INodeDouble argC, IExpressionNode.INodeDouble argD) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
      this.argD = argD;
    }
    public final IExpressionNode.INodeDouble argC;
    public final IExpressionNode.INodeDouble argD;

    public boolean evaluate() {
      return NodeFuncDoubleDoubleDoubleDoubleToBoolean.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate(), this.argD.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncDoubleDoubleDoubleDoubleToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncDoubleDoubleDoubleDoubleToBoolean(a, b, c, d), (a, b, c, d) -> new FuncDoubleDoubleDoubleDoubleToBoolean(a, b, c, d));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncDoubleDoubleDoubleDoubleToBoolean(a, b, c, d), (a, b, c, d) -> NodeConstantBoolean.of(NodeFuncDoubleDoubleDoubleDoubleToBoolean.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate(), d.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncDoubleDoubleDoubleDoubleToBoolean.this.canInline) {
        if (NodeFuncDoubleDoubleDoubleDoubleToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncDoubleDoubleDoubleDoubleToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD });
    }

    public String toString() {
      return NodeFuncDoubleDoubleDoubleDoubleToBoolean.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString(), this.argD.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncDoubleDoubleDoubleDoubleToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC, this.argD });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncDoubleDoubleDoubleDoubleToBoolean other = (FuncDoubleDoubleDoubleDoubleToBoolean)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC) &&
        Objects.equals(this.argD, other.argD));
    }
  }
}
