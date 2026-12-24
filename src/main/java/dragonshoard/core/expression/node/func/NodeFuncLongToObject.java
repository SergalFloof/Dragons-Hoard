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

public class NodeFuncLongToObject<R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncLongToObject<R> function;
  private final StringFunctionBi stringFunction;
  private final Class<R> returnType;

  public NodeFuncLongToObject(String name, Class<R> returnType, IFuncLongToObject<R> function) {
    this(returnType, function, a -> "[ long -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ")");
  }

  public NodeFuncLongToObject(Class<R> returnType, IFuncLongToObject<R> function, StringFunctionBi stringFunction) {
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

  public NodeFuncLongToObject<R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncLongToObject<R> {
    R apply(long param1Long); }
  public FuncLongToObject create(IExpressionNode.INodeLong argA) {
    return new FuncLongToObject(argA);
  }

  public class FuncLongToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncLongToObject(IExpressionNode.INodeLong argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeLong argA;

    public Class<R> getType() {
      return NodeFuncLongToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncLongToObject.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncLongToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncLongToObject(a), a -> new FuncLongToObject(a));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncLongToObject(a), a -> new NodeConstantObject(NodeFuncLongToObject.this.returnType, NodeFuncLongToObject.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongToObject.this.canInline) {
        if (NodeFuncLongToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncLongToObject.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongToObject other = (FuncLongToObject)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
