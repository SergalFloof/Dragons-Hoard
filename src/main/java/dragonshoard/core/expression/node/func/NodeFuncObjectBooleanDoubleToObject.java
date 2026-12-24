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

public class NodeFuncObjectBooleanDoubleToObject<A, R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncObjectBooleanDoubleToObject<A, R> function;
  private final StringFunctionQuad stringFunction;
  private final Class<A> argTypeA;
  private final Class<R> returnType;

  public NodeFuncObjectBooleanDoubleToObject(String name, Class<A> argTypeA, Class<R> returnType, IFuncObjectBooleanDoubleToObject<A, R> function) {
    this(argTypeA, returnType, function, (a, b, c) -> "[ " + NodeTypes.getName(argTypeA) + ", boolean, double -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ", " + b + ", " + c + ")");
  }

  public NodeFuncObjectBooleanDoubleToObject(Class<A> argTypeA, Class<R> returnType, IFuncObjectBooleanDoubleToObject<A, R> function, StringFunctionQuad stringFunction) {
    this.argTypeA = argTypeA;
    this.returnType = returnType;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public Class<R> getType() {
    return this.returnType;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}");
  }

  public NodeFuncObjectBooleanDoubleToObject<A, R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble c = stack.popDouble();
    IExpressionNode.INodeBoolean b = stack.popBoolean();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b, c);
  }
  @FunctionalInterface
  public static interface IFuncObjectBooleanDoubleToObject<A, R> {
    R apply(A param1A, boolean param1Boolean, double param1Double); }
  public FuncObjectBooleanDoubleToObject create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeDouble argC) {
    return new FuncObjectBooleanDoubleToObject(argA, argB, argC);
  }

  public class FuncObjectBooleanDoubleToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeObject<A> argA;

    public FuncObjectBooleanDoubleToObject(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeDouble argC) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
    }
    public final IExpressionNode.INodeBoolean argB;
    public final IExpressionNode.INodeDouble argC;

    public Class<R> getType() {
      return NodeFuncObjectBooleanDoubleToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncObjectBooleanDoubleToObject.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncObjectBooleanDoubleToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectBooleanDoubleToObject(a, b, c), (a, b, c) -> new FuncObjectBooleanDoubleToObject(a, b, c));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectBooleanDoubleToObject(a, b, c), (a, b, c) -> new NodeConstantObject(NodeFuncObjectBooleanDoubleToObject.this.returnType, NodeFuncObjectBooleanDoubleToObject.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectBooleanDoubleToObject.this.canInline) {
        if (NodeFuncObjectBooleanDoubleToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectBooleanDoubleToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC });
    }

    public String toString() {
      return NodeFuncObjectBooleanDoubleToObject.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectBooleanDoubleToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectBooleanDoubleToObject other = (FuncObjectBooleanDoubleToObject)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC));
    }
  }
}
