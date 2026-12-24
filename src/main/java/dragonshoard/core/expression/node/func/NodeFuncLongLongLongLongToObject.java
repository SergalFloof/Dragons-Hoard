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

public class NodeFuncLongLongLongLongToObject<R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncLongLongLongLongToObject<R> function;
  private final StringFunctionPenta stringFunction;
  private final Class<R> returnType;

  public NodeFuncLongLongLongLongToObject(String name, Class<R> returnType, IFuncLongLongLongLongToObject<R> function) {
    this(returnType, function, (a, b, c, d) -> "[ long, long, long, long -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ", " + b + ", " + c + ", " + d + ")");
  }

  public NodeFuncLongLongLongLongToObject(Class<R> returnType, IFuncLongLongLongLongToObject<R> function, StringFunctionPenta stringFunction) {
    this.returnType = returnType;

    this.function = function;
    this.stringFunction = stringFunction;
  }

  public Class<R> getType() {
    return this.returnType;
  }

  public String toString() {
    return this.stringFunction.apply("{A}", "{B}", "{C}", "{D}");
  }

  public NodeFuncLongLongLongLongToObject<R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeLong d = stack.popLong();
    IExpressionNode.INodeLong c = stack.popLong();
    IExpressionNode.INodeLong b = stack.popLong();
    IExpressionNode.INodeLong a = stack.popLong();

    return create(a, b, c, d);
  }
  @FunctionalInterface
  public static interface IFuncLongLongLongLongToObject<R> {
    R apply(long param1Long1, long param1Long2, long param1Long3, long param1Long4); }
  public FuncLongLongLongLongToObject create(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeLong argC, IExpressionNode.INodeLong argD) {
    return new FuncLongLongLongLongToObject(argA, argB, argC, argD);
  }

  public class FuncLongLongLongLongToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeLong argA;
    public final IExpressionNode.INodeLong argB;

    public FuncLongLongLongLongToObject(IExpressionNode.INodeLong argA, IExpressionNode.INodeLong argB, IExpressionNode.INodeLong argC, IExpressionNode.INodeLong argD) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
      this.argD = argD;
    }
    public final IExpressionNode.INodeLong argC;
    public final IExpressionNode.INodeLong argD;

    public Class<R> getType() {
      return NodeFuncLongLongLongLongToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncLongLongLongLongToObject.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate(), this.argD.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncLongLongLongLongToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncLongLongLongLongToObject(a, b, c, d), (a, b, c, d) -> new FuncLongLongLongLongToObject(a, b, c, d));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncLongLongLongLongToObject(a, b, c, d), (a, b, c, d) -> new NodeConstantObject(NodeFuncLongLongLongLongToObject.this.returnType, NodeFuncLongLongLongLongToObject.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate(), d.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncLongLongLongLongToObject.this.canInline) {
        if (NodeFuncLongLongLongLongToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncLongLongLongLongToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD });
    }

    public String toString() {
      return NodeFuncLongLongLongLongToObject.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString(), this.argD.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncLongLongLongLongToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC, this.argD });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncLongLongLongLongToObject other = (FuncLongLongLongLongToObject)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC) &&
        Objects.equals(this.argD, other.argD));
    }
  }
}
