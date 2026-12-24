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

public class NodeFuncObjectDoubleObjectToObject<A, C, R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncObjectDoubleObjectToObject<A, C, R> function;
  private final StringFunctionQuad stringFunction;
  private final Class<A> argTypeA;
  private final Class<C> argTypeC;
  private final Class<R> returnType;

  public NodeFuncObjectDoubleObjectToObject(String name, Class<A> argTypeA, Class<C> argTypeC, Class<R> returnType, IFuncObjectDoubleObjectToObject<A, C, R> function) {
    this(argTypeA, argTypeC, returnType, function, (a, b, c) -> "[ " + NodeTypes.getName(argTypeA) + ", double, " + NodeTypes.getName(argTypeC) + " -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ", " + b + ", " + c + ")");
  }

  public NodeFuncObjectDoubleObjectToObject(Class<A> argTypeA, Class<C> argTypeC, Class<R> returnType, IFuncObjectDoubleObjectToObject<A, C, R> function, StringFunctionQuad stringFunction) {
    this.argTypeA = argTypeA;
    this.argTypeC = argTypeC;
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

  public NodeFuncObjectDoubleObjectToObject<A, C, R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeObject<C> c = stack.popObject(this.argTypeC);
    IExpressionNode.INodeDouble b = stack.popDouble();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b, c);
  }
  @FunctionalInterface
  public static interface IFuncObjectDoubleObjectToObject<A, C, R> {
    R apply(A param1A, double param1Double, C param1C); }
  public FuncObjectDoubleObjectToObject create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeDouble argB, IExpressionNode.INodeObject<C> argC) {
    return new FuncObjectDoubleObjectToObject(argA, argB, argC);
  }

  public class FuncObjectDoubleObjectToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeObject<A> argA;

    public FuncObjectDoubleObjectToObject(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeDouble argB, IExpressionNode.INodeObject<C> argC) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
    }
    public final IExpressionNode.INodeDouble argB;
    public final IExpressionNode.INodeObject<C> argC;

    public Class<R> getType() {
      return NodeFuncObjectDoubleObjectToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncObjectDoubleObjectToObject.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncObjectDoubleObjectToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectDoubleObjectToObject(a, b, c), (a, b, c) -> new FuncObjectDoubleObjectToObject(a, b, c));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectDoubleObjectToObject(a, b, c), (a, b, c) -> new NodeConstantObject(NodeFuncObjectDoubleObjectToObject.this.returnType, NodeFuncObjectDoubleObjectToObject.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectDoubleObjectToObject.this.canInline) {
        if (NodeFuncObjectDoubleObjectToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectDoubleObjectToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC });
    }

    public String toString() {
      return NodeFuncObjectDoubleObjectToObject.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectDoubleObjectToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectDoubleObjectToObject other = (FuncObjectDoubleObjectToObject)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC));
    }
  }
}
