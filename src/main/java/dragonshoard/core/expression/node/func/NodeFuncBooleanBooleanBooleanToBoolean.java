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

public class NodeFuncBooleanBooleanBooleanToBoolean
  extends NodeFuncBase
  implements INodeFunc.INodeFuncBoolean
{
  public final IFuncBooleanBooleanBooleanToBoolean function;
  private final StringFunctionQuad stringFunction;

  public NodeFuncBooleanBooleanBooleanToBoolean(String name, IFuncBooleanBooleanBooleanToBoolean function) {
    this(function, (a, b, c) -> "[ boolean, boolean, boolean -> boolean ] " + name + "(" + a + ", " + b + ", " + c + ")");
  }

  public NodeFuncBooleanBooleanBooleanToBoolean(IFuncBooleanBooleanBooleanToBoolean function, StringFunctionQuad stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}");
  }

  public NodeFuncBooleanBooleanBooleanToBoolean setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean c = stack.popBoolean();
    IExpressionNode.INodeBoolean b = stack.popBoolean();
    IExpressionNode.INodeBoolean a = stack.popBoolean();

    return create(a, b, c);
  }
  @FunctionalInterface
  public static interface IFuncBooleanBooleanBooleanToBoolean {
    boolean apply(boolean param1Boolean1, boolean param1Boolean2, boolean param1Boolean3); }
  public FuncBooleanBooleanBooleanToBoolean create(IExpressionNode.INodeBoolean argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC) {
    return new FuncBooleanBooleanBooleanToBoolean(argA, argB, argC);
  }

  public class FuncBooleanBooleanBooleanToBoolean
    implements IExpressionNode.INodeBoolean, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeBoolean argA;

    public FuncBooleanBooleanBooleanToBoolean(IExpressionNode.INodeBoolean argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
    }
    public final IExpressionNode.INodeBoolean argB;
    public final IExpressionNode.INodeBoolean argC;

    public boolean evaluate() {
      return NodeFuncBooleanBooleanBooleanToBoolean.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate());
    }

    public IExpressionNode.INodeBoolean inline() {
      if (!NodeFuncBooleanBooleanBooleanToBoolean.this.canInline)
      {
        return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncBooleanBooleanBooleanToBoolean(a, b, c), (a, b, c) -> new FuncBooleanBooleanBooleanToBoolean(a, b, c));
      }

      return (IExpressionNode.INodeBoolean)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncBooleanBooleanBooleanToBoolean(a, b, c), (a, b, c) -> NodeConstantBoolean.of(NodeFuncBooleanBooleanBooleanToBoolean.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncBooleanBooleanBooleanToBoolean.this.canInline) {
        if (NodeFuncBooleanBooleanBooleanToBoolean.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncBooleanBooleanBooleanToBoolean.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC });
    }

    public String toString() {
      return NodeFuncBooleanBooleanBooleanToBoolean.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncBooleanBooleanBooleanToBoolean.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncBooleanBooleanBooleanToBoolean other = (FuncBooleanBooleanBooleanToBoolean)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC));
    }
  }
}
