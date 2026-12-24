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

public class NodeFuncLongLongToObject<R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncLongLongToObject<R> function;
  private final StringFunctionTri stringFunction;
  private final Class<R> returnType;

  public NodeFuncLongLongToObject(String name, Class<R> returnType, IFuncLongLongToObject<R> function) {
    this(returnType, function, (a, b) -> "[ long, long -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ", " + b + ")");
  }

  public NodeFuncLongLongToObject(Class<R> returnType, IFuncLongLongToObject<R> function, StringFunctionTri stringFunction) {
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

  public NodeFuncLongLongToObject<R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong b = stack.popLong();
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a, b);
  }
  @FunctionalInterface
  public static interface IFuncLongLongToObject<R> {
    R apply(long param1Long1, long param1Long2); }
  public FuncLongLongToObject create(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB) {
    return new FuncLongLongToObject(argA, argB);
  }

  public class FuncLongLongToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public FuncLongLongToObject(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB) {
      this.argA = argA;
      this.argB = argB;
    }
    public final IExpressionNode.INodeLong argA;
    public final IExpressionNode.INodeLong argB;

    public Class<R> getType() {
      return NodeFuncLongLongToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncLongLongToObject.this.function.apply(this.argA.evaluate(), this.argB.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncLongLongToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncLongLongToObject(a, b), (a, b) -> new FuncLongLongToObject(a, b));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (a, b) -> new FuncLongLongToObject(a, b), (a, b) -> new NodeConstantObject(NodeFuncLongLongToObject.this.returnType, NodeFuncLongLongToObject.this.function.apply(a.evaluate(), b.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongLongToObject.this.canInline) {
        if (NodeFuncLongLongToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongLongToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB });
    }

    public String toString() {
      return NodeFuncLongLongToObject.this.stringFunction.apply(this.argA.toString(), this.argB.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongLongToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongLongToObject other = (FuncLongLongToObject)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB));
    }
  }
}
