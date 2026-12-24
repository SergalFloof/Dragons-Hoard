package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.NodeInliningHelper;
import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeTypes;
import dragonshoard.core.expression.node.value.NodeConstantObject;
import java.util.Objects;

public class NodeFuncDoubleDoubleDoubleDoubleToObject<R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncDoubleDoubleDoubleDoubleToObject<R> function;
  private final StringFunctionPenta stringFunction;
  private final Class<R> returnType;

  public NodeFuncDoubleDoubleDoubleDoubleToObject(String name, Class<R> returnType, IFuncDoubleDoubleDoubleDoubleToObject<R> function) {
    this(returnType, function, (a, b, c, d) -> "[ double, double, double, double -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ", " + b + ", " + c + ", " + d + ")");
  }

  public NodeFuncDoubleDoubleDoubleDoubleToObject(Class<R> returnType, IFuncDoubleDoubleDoubleDoubleToObject<R> function, StringFunctionPenta stringFunction) {
    this.returnType = returnType;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public Class<R> getType() {
    return this.returnType;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}", "{D}");
  }

  public NodeFuncDoubleDoubleDoubleDoubleToObject<R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble d = stack.popDouble();
    IExpressionNode.INodeDouble c = stack.popDouble();
    IExpressionNode.INodeDouble b = stack.popDouble();
    IExpressionNode.INodeDouble a = stack.popDouble();

    return create(a, b, c, d);
  }
  @FunctionalInterface
  public static interface IFuncDoubleDoubleDoubleDoubleToObject<R> {
    R apply(double param1Double1, double param1Double2, double param1Double3, double param1Double4); }
  public FuncDoubleDoubleDoubleDoubleToObject create(IExpressionNode.INodeDouble argA, IExpressionNode.INodeDouble argB, IExpressionNode.INodeDouble argC, IExpressionNode.INodeDouble argD) {
    return new FuncDoubleDoubleDoubleDoubleToObject(argA, argB, argC, argD);
  }

  public class FuncDoubleDoubleDoubleDoubleToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeDouble argA;
    public final IExpressionNode.INodeDouble argB;

    public FuncDoubleDoubleDoubleDoubleToObject(IExpressionNode.INodeDouble argA, IExpressionNode.INodeDouble argB, IExpressionNode.INodeDouble argC, IExpressionNode.INodeDouble argD) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
      this.argD = argD;
    }
    public final IExpressionNode.INodeDouble argC;
    public final IExpressionNode.INodeDouble argD;

    public Class<R> getType() {
      return NodeFuncDoubleDoubleDoubleDoubleToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncDoubleDoubleDoubleDoubleToObject.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate(), this.argD.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncDoubleDoubleDoubleDoubleToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncDoubleDoubleDoubleDoubleToObject(a, b, c, d), (a, b, c, d) -> new FuncDoubleDoubleDoubleDoubleToObject(a, b, c, d));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncDoubleDoubleDoubleDoubleToObject(a, b, c, d), (a, b, c, d) -> new NodeConstantObject(NodeFuncDoubleDoubleDoubleDoubleToObject.this.returnType, NodeFuncDoubleDoubleDoubleDoubleToObject.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate(), d.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncDoubleDoubleDoubleDoubleToObject.this.canInline) {
        if (NodeFuncDoubleDoubleDoubleDoubleToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncDoubleDoubleDoubleDoubleToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD });
    }

    public String toString() {
      return NodeFuncDoubleDoubleDoubleDoubleToObject.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString(), this.argD.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncDoubleDoubleDoubleDoubleToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC, this.argD });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncDoubleDoubleDoubleDoubleToObject other = (FuncDoubleDoubleDoubleDoubleToObject)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC) &&
        Objects.equals(this.argD, other.argD));
    }
  }
}
