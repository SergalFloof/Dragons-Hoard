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

public class NodeFuncObjectLongDoubleToObject<A, R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncObjectLongDoubleToObject<A, R> function;
  private final StringFunctionQuad stringFunction;
  private final Class<A> argTypeA;
  private final Class<R> returnType;

  public NodeFuncObjectLongDoubleToObject(String name, Class<A> argTypeA, Class<R> returnType, IFuncObjectLongDoubleToObject<A, R> function) {
    this(argTypeA, returnType, function, (a, b, c) -> "[ " + NodeTypes.getName(argTypeA) + ", long, double -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ", " + b + ", " + c + ")");
  }

  public NodeFuncObjectLongDoubleToObject(Class<A> argTypeA, Class<R> returnType, IFuncObjectLongDoubleToObject<A, R> function, StringFunctionQuad stringFunction) {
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

  public NodeFuncObjectLongDoubleToObject<A, R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble c = stack.popDouble();
    IExpressionNode.INodeLong b = stack.popLong();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b, c);
  }
  @FunctionalInterface
  public static interface IFuncObjectLongDoubleToObject<A, R> {
    R apply(A param1A, long param1Long, double param1Double); }
  public FuncObjectLongDoubleToObject create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeDouble argC) {
    return new FuncObjectLongDoubleToObject(argA, argB, argC);
  }

  public class FuncObjectLongDoubleToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeObject<A> argA;

    public FuncObjectLongDoubleToObject(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeDouble argC) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
    }
    public final IExpressionNode.INodeLong argB;
    public final IExpressionNode.INodeDouble argC;

    public Class<R> getType() {
      return NodeFuncObjectLongDoubleToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncObjectLongDoubleToObject.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncObjectLongDoubleToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectLongDoubleToObject(a, b, c), (a, b, c) -> new FuncObjectLongDoubleToObject(a, b, c));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectLongDoubleToObject(a, b, c), (a, b, c) -> new NodeConstantObject(NodeFuncObjectLongDoubleToObject.this.returnType, NodeFuncObjectLongDoubleToObject.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectLongDoubleToObject.this.canInline) {
        if (NodeFuncObjectLongDoubleToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectLongDoubleToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC });
    }

    public String toString() {
      return NodeFuncObjectLongDoubleToObject.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectLongDoubleToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectLongDoubleToObject other = (FuncObjectLongDoubleToObject)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC));
    }
  }
}
