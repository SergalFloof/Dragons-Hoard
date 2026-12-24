package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeConstantLong;
import java.util.Objects;

public class NodeFuncDoubleDoubleDoubleDoubleToLong
  extends NodeFuncBase
  implements INodeFunc.INodeFuncLong
{
  public final IFuncDoubleDoubleDoubleDoubleToLong function;
  private final StringFunctionPenta stringFunction;

  public NodeFuncDoubleDoubleDoubleDoubleToLong(String name, IFuncDoubleDoubleDoubleDoubleToLong function) {
    this(function, (a, b, c, d) -> "[ double, double, double, double -> long ] " + name + "(" + a + ", " + b + ", " + c + ", " + d + ")");
  }

  public NodeFuncDoubleDoubleDoubleDoubleToLong(IFuncDoubleDoubleDoubleDoubleToLong function, StringFunctionPenta stringFunction) {
    this.function = function;
    this.stringFunction = stringFunction;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}", "{D}");
  }

  public NodeFuncDoubleDoubleDoubleDoubleToLong setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble d = stack.popDouble();
    IExpressionNode.INodeDouble c = stack.popDouble();
    IExpressionNode.INodeDouble b = stack.popDouble();
    IExpressionNode.INodeDouble a = stack.popDouble();

    return create(a, b, c, d);
  }
  @FunctionalInterface
  public static interface IFuncDoubleDoubleDoubleDoubleToLong {
    long apply(double param1Double1, double param1Double2, double param1Double3, double param1Double4); }
  public FuncDoubleDoubleDoubleDoubleToLong create(IExpressionNode.INodeDouble argA, IExpressionNode.INodeDouble argB, IExpressionNode.INodeDouble argC, IExpressionNode.INodeDouble argD) {
    return new FuncDoubleDoubleDoubleDoubleToLong(argA, argB, argC, argD);
  }

  public class FuncDoubleDoubleDoubleDoubleToLong
    implements IExpressionNode.INodeLong, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeDouble argA;
    public final IExpressionNode.INodeDouble argB;

    public FuncDoubleDoubleDoubleDoubleToLong(IExpressionNode.INodeDouble argA, IExpressionNode.INodeDouble argB, IExpressionNode.INodeDouble argC, IExpressionNode.INodeDouble argD) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
      this.argD = argD;
    }
    public final IExpressionNode.INodeDouble argC;
    public final IExpressionNode.INodeDouble argD;

    public long evaluate() {
      return NodeFuncDoubleDoubleDoubleDoubleToLong.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate(), this.argD.evaluate());
    }

    public IExpressionNode.INodeLong inline() {
      if (!NodeFuncDoubleDoubleDoubleDoubleToLong.this.canInline)
      {
        return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncDoubleDoubleDoubleDoubleToLong(a, b, c, d), (a, b, c, d) -> new FuncDoubleDoubleDoubleDoubleToLong(a, b, c, d));
      }

      return (IExpressionNode.INodeLong)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncDoubleDoubleDoubleDoubleToLong(a, b, c, d), (a, b, c, d) -> NodeConstantLong.of(NodeFuncDoubleDoubleDoubleDoubleToLong.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate(), d.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncDoubleDoubleDoubleDoubleToLong.this.canInline) {
        if (NodeFuncDoubleDoubleDoubleDoubleToLong.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncDoubleDoubleDoubleDoubleToLong.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD });
    }

    public String toString() {
      return NodeFuncDoubleDoubleDoubleDoubleToLong.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString(), this.argD.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncDoubleDoubleDoubleDoubleToLong.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC, this.argD });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncDoubleDoubleDoubleDoubleToLong other = (FuncDoubleDoubleDoubleDoubleToLong)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC) &&
        Objects.equals(this.argD, other.argD));
    }
  }
}
