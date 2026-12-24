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

public class NodeFuncBooleanToObject<R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncBooleanToObject<R> function;
  private final StringFunctionBi stringFunction;
  private final Class<R> returnType;

  public NodeFuncBooleanToObject(String name, Class<R> returnType, IFuncBooleanToObject<R> function) {
    this(returnType, function, a -> "[ boolean -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ")");
  }

  public NodeFuncBooleanToObject(Class<R> returnType, IFuncBooleanToObject<R> function, StringFunctionBi stringFunction) {
    this.returnType = returnType;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public Class<R> getType() {
    return this.returnType;
  }

  public String toString() {
    return this.stringFunction.apply("{A}");
  }

  public NodeFuncBooleanToObject<R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean a = stack.popBoolean();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncBooleanToObject<R> {
    R apply(boolean param1Boolean); }
  public FuncBooleanToObject create(IExpressionNode.INodeBoolean argA) {
    return new FuncBooleanToObject(argA);
  }

  public class FuncBooleanToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncBooleanToObject(IExpressionNode.INodeBoolean argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeBoolean argA;

    public Class<R> getType() {
      return NodeFuncBooleanToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncBooleanToObject.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncBooleanToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncBooleanToObject(a), a -> new FuncBooleanToObject(a));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncBooleanToObject(a), a -> new NodeConstantObject(NodeFuncBooleanToObject.this.returnType, NodeFuncBooleanToObject.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncBooleanToObject.this.canInline) {
        if (NodeFuncBooleanToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncBooleanToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncBooleanToObject.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncBooleanToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncBooleanToObject other = (FuncBooleanToObject)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
