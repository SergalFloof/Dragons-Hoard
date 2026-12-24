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

public class NodeFuncBooleanBooleanBooleanBooleanToBoolean
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncBooleanBooleanBooleanBooleanToBoolean function;
  private final StringFunctionPenta stringFunction;

  public NodeFuncBooleanBooleanBooleanBooleanToBoolean(String name, IFuncBooleanBooleanBooleanBooleanToBoolean function) {
    this(function, (a, b, c, d) -> "[ boolean, boolean, boolean, boolean -> boolean ] " + name + "(" + a + ", " + b + ", " + c + ", " + d + ")");
  }

  public NodeFuncBooleanBooleanBooleanBooleanToBoolean(IFuncBooleanBooleanBooleanBooleanToBoolean function, StringFunctionPenta stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}", "{D}");
  }

  public NodeFuncBooleanBooleanBooleanBooleanToBoolean setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean d = stack.popBoolean();
    IExpressionNode.INodeBoolean c = stack.popBoolean();
    IExpressionNode.INodeBoolean b = stack.popBoolean();
    IExpressionNode.INodeBoolean a = stack.popBoolean();

    return create(a, b, c, d);
  }
  @FunctionalInterface
  public static interface IFuncBooleanBooleanBooleanBooleanToBoolean {
    boolean apply(boolean param1Boolean1, boolean param1Boolean2, boolean param1Boolean3, boolean param1Boolean4); }
  public FuncBooleanBooleanBooleanBooleanToBoolean create(IExpressionNode.INodeBoolean argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC, IExpressionNode.INodeBoolean argD) {
    return new FuncBooleanBooleanBooleanBooleanToBoolean(argA, argB, argC, argD);
  }

  public class FuncBooleanBooleanBooleanBooleanToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeBoolean argA;
    public final IExpressionNode.INodeBoolean argB;

    public FuncBooleanBooleanBooleanBooleanToBoolean(IExpressionNode.INodeBoolean argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC, IExpressionNode.INodeBoolean argD) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
      this.argD = argD;
    }
    public final IExpressionNode.INodeBoolean argC;
    public final IExpressionNode.INodeBoolean argD;

    public boolean evaluate() {
      return NodeFuncBooleanBooleanBooleanBooleanToBoolean.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate(), this.argD.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncBooleanBooleanBooleanBooleanToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncBooleanBooleanBooleanBooleanToBoolean(a, b, c, d), (a, b, c, d) -> new FuncBooleanBooleanBooleanBooleanToBoolean(a, b, c, d));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncBooleanBooleanBooleanBooleanToBoolean(a, b, c, d), (a, b, c, d) -> NodeConstantBoolean.of(NodeFuncBooleanBooleanBooleanBooleanToBoolean.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate(), d.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncBooleanBooleanBooleanBooleanToBoolean.this.canInline) {
        if (NodeFuncBooleanBooleanBooleanBooleanToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncBooleanBooleanBooleanBooleanToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD });
    }

    public String toString() {
      return NodeFuncBooleanBooleanBooleanBooleanToBoolean.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString(), this.argD.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncBooleanBooleanBooleanBooleanToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC, this.argD });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncBooleanBooleanBooleanBooleanToBoolean other = (FuncBooleanBooleanBooleanBooleanToBoolean)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC) &&
        Objects.equals(this.argD, other.argD));
    }
  }
}
