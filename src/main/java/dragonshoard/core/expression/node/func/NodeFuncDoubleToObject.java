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

public class NodeFuncDoubleToObject<R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncDoubleToObject<R> function;
  private final StringFunctionBi stringFunction;
  private final Class<R> returnType;

  public NodeFuncDoubleToObject(String name, Class<R> returnType, IFuncDoubleToObject<R> function) {
    this(returnType, function, a -> "[ double -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ")");
  }

  public NodeFuncDoubleToObject(Class<R> returnType, IFuncDoubleToObject<R> function, StringFunctionBi stringFunction) {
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

  public NodeFuncDoubleToObject<R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeDouble a = stack.popDouble();

    return create(a);
  }
  @FunctionalInterface
  public static interface IFuncDoubleToObject<R> {
    R apply(double param1Double); }
  public FuncDoubleToObject create(IExpressionNode.INodeDouble argA) {
    return new FuncDoubleToObject(argA);
  }

  public class FuncDoubleToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncDoubleToObject(IExpressionNode.INodeDouble argA) {
      this.argA = argA;
    }

    public final IExpressionNode.INodeDouble argA;

    public Class<R> getType() {
      return NodeFuncDoubleToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncDoubleToObject.this.function.apply(this.argA.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncDoubleToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncDoubleToObject(a), a -> new FuncDoubleToObject(a));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, a -> new FuncDoubleToObject(a), a -> new NodeConstantObject(NodeFuncDoubleToObject.this.returnType, NodeFuncDoubleToObject.this.function.apply(a.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncDoubleToObject.this.canInline) {
        if (NodeFuncDoubleToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncDoubleToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn((IExpressionNode)this.argA);
    }

    public String toString() {
      return NodeFuncDoubleToObject.this.stringFunction.apply(this.argA.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncDoubleToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncDoubleToObject other = (FuncDoubleToObject)obj;
      return Objects.equals(this.argA, other.argA);
    }
  }
}
