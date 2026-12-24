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

public class NodeFuncObjectBooleanBooleanToObject<A, R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncObjectBooleanBooleanToObject<A, R> function;
  private final StringFunctionQuad stringFunction;
  private final Class<A> argTypeA;
  private final Class<R> returnType;

  public NodeFuncObjectBooleanBooleanToObject(String name, Class<A> argTypeA, Class<R> returnType, IFuncObjectBooleanBooleanToObject<A, R> function) {
    this(argTypeA, returnType, function, (a, b, c) -> "[ " + NodeTypes.getName(argTypeA) + ", boolean, boolean -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ", " + b + ", " + c + ")");
  }

  public NodeFuncObjectBooleanBooleanToObject(Class<A> argTypeA, Class<R> returnType, IFuncObjectBooleanBooleanToObject<A, R> function, StringFunctionQuad stringFunction) {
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

  public NodeFuncObjectBooleanBooleanToObject<A, R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean c = stack.popBoolean();
    IExpressionNode.INodeBoolean b = stack.popBoolean();
    IExpressionNode.INodeObject<A> a = stack.popObject(this.argTypeA);

    return create(a, b, c);
  }
  @FunctionalInterface
  public static interface IFuncObjectBooleanBooleanToObject<A, R> {
    R apply(A param1A, boolean param1Boolean1, boolean param1Boolean2); }
  public FuncObjectBooleanBooleanToObject create(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC) {
    return new FuncObjectBooleanBooleanToObject(argA, argB, argC);
  }

  public class FuncObjectBooleanBooleanToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeObject<A> argA;

    public FuncObjectBooleanBooleanToObject(IExpressionNode.INodeObject<A> argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
    }
    public final IExpressionNode.INodeBoolean argB;
    public final IExpressionNode.INodeBoolean argC;

    public Class<R> getType() {
      return NodeFuncObjectBooleanBooleanToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncObjectBooleanBooleanToObject.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncObjectBooleanBooleanToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectBooleanBooleanToObject(a, b, c), (a, b, c) -> new FuncObjectBooleanBooleanToObject(a, b, c));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (a, b, c) -> new FuncObjectBooleanBooleanToObject(a, b, c), (a, b, c) -> new NodeConstantObject(NodeFuncObjectBooleanBooleanToObject.this.returnType, NodeFuncObjectBooleanBooleanToObject.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncObjectBooleanBooleanToObject.this.canInline) {
        if (NodeFuncObjectBooleanBooleanToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncObjectBooleanBooleanToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC });
    }

    public String toString() {
      return NodeFuncObjectBooleanBooleanToObject.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncObjectBooleanBooleanToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncObjectBooleanBooleanToObject other = (FuncObjectBooleanBooleanToObject)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC));
    }
  }
}
