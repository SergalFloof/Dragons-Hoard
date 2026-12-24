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

public class NodeFuncObjectDoubleDoubleToObject<A, R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncObjectDoubleDoubleToObject<A, R> function;
  private final StringFunctionQuad stringFunction;
  private final Class<A> argTypeA;
  private final Class<R> returnType;

  public NodeFuncObjectDoubleDoubleToObject(String name, Class<A> argTypeA, Class<R> returnType, IFuncObjectDoubleDoubleToObject<A, R> function) {
    this(argTypeA, returnType, function, (a, b, c) -> "[ " + NodeTypes.getName(argTypeA) + ", double, double -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ", " + b + ", " + c + ")");
  }

  public NodeFuncObjectDoubleDoubleToObject(Class<A> argTypeA, Class<R> returnType, IFuncObjectDoubleDoubleToObject<A, R> function, StringFunctionQuad stringFunction) {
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

  public NodeFuncObjectDoubleDoubleToObject<A, R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble c = stack.popDouble();
    IExpressionNode.INodeDouble b = stack.popDouble();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b, c);
  }
  @FunctionalInterface
  public static interface IFuncObjectDoubleDoubleToObject<A, R> {
    R apply(A param1A, double param1Double1, double param1Double2); }
  public FuncObjectDoubleDoubleToObject create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeDouble argB, IExpressionNode.INodeDouble argC) {
    return new FuncObjectDoubleDoubleToObject(argA, argB, argC);
  }

  public class FuncObjectDoubleDoubleToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeObject<A> argA;

    public FuncObjectDoubleDoubleToObject(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeDouble argB, IExpressionNode.INodeDouble argC) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
    }
    public final IExpressionNode.INodeDouble argB;
    public final IExpressionNode.INodeDouble argC;

    public Class<R> getType() {
      return NodeFuncObjectDoubleDoubleToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncObjectDoubleDoubleToObject.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncObjectDoubleDoubleToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectDoubleDoubleToObject(a, b, c), (a, b, c) -> new FuncObjectDoubleDoubleToObject(a, b, c));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectDoubleDoubleToObject(a, b, c), (a, b, c) -> new NodeConstantObject(NodeFuncObjectDoubleDoubleToObject.this.returnType, NodeFuncObjectDoubleDoubleToObject.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectDoubleDoubleToObject.this.canInline) {
        if (NodeFuncObjectDoubleDoubleToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectDoubleDoubleToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC });
    }

    public String toString() {
      return NodeFuncObjectDoubleDoubleToObject.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectDoubleDoubleToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectDoubleDoubleToObject other = (FuncObjectDoubleDoubleToObject)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC));
    }
  }
}
