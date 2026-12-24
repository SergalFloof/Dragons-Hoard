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

public class NodeFuncObjectBooleanToObject<A, R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncObjectBooleanToObject<A, R> function;
  private final StringFunctionTri stringFunction;
  private final Class<A> argTypeA;
  private final Class<R> returnType;

  public NodeFuncObjectBooleanToObject(String name, Class<A> argTypeA, Class<R> returnType, IFuncObjectBooleanToObject<A, R> function) {
    this(argTypeA, returnType, function, (a, b) -> "[ " + NodeTypes.getName(argTypeA) + ", boolean -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncObjectBooleanToObject(Class<A> argTypeA, Class<R> returnType, IFuncObjectBooleanToObject<A, R> function, StringFunctionTri stringFunction) {
    this.argTypeA = argTypeA;
    this.returnType = returnType;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public Class<R> getType() {
    return this.returnType;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}");
  }

  public NodeFuncObjectBooleanToObject<A, R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean b = stack.popBoolean();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncObjectBooleanToObject<A, R> {
    R apply(A param1A, boolean param1Boolean); }
  public FuncObjectBooleanToObject create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeBoolean argB) {
    return new FuncObjectBooleanToObject(argA, argB);
  }

  public class FuncObjectBooleanToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncObjectBooleanToObject(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeBoolean argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeObject<A> argA;
    public final IExpressionNode.INodeBoolean argB;

    public Class<R> getType() {
      return NodeFuncObjectBooleanToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncObjectBooleanToObject.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncObjectBooleanToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectBooleanToObject(a, b), (a, b) -> new FuncObjectBooleanToObject(a, b));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncObjectBooleanToObject(a, b), (a, b) -> new NodeConstantObject(NodeFuncObjectBooleanToObject.this.returnType, NodeFuncObjectBooleanToObject.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectBooleanToObject.this.canInline) {
        if (NodeFuncObjectBooleanToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectBooleanToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncObjectBooleanToObject.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectBooleanToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectBooleanToObject other = (FuncObjectBooleanToObject)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
