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

public class NodeFuncBooleanBooleanBooleanBooleanToObject<R>
  extends NodeFuncBase
  implements INodeFunc.INodeFuncObject<R>
{
  public final IFuncBooleanBooleanBooleanBooleanToObject<R> function;
  private final StringFunctionPenta stringFunction;
  private final Class<R> returnType;

  public NodeFuncBooleanBooleanBooleanBooleanToObject(String name, Class<R> returnType, IFuncBooleanBooleanBooleanBooleanToObject<R> function) {
    this(returnType, function, (a, b, c, d) -> "[ boolean, boolean, boolean, boolean -> " + NodeTypes.getName(returnType) + " ] " + name + "(" + a + ", " + b + ", " + c + ", " + d + ")");
  }

  public NodeFuncBooleanBooleanBooleanBooleanToObject(Class<R> returnType, IFuncBooleanBooleanBooleanBooleanToObject<R> function, StringFunctionPenta stringFunction) {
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

  public NodeFuncBooleanBooleanBooleanBooleanToObject<R> setNeverInline() {
    super.setNeverInline();
    return this;
  }

  public IExpressionNode.INodeObject<R> getNode(INodeStack stack) throws InvalidExpressionException {
    IExpressionNode.INodeBoolean d = stack.popBoolean();
    IExpressionNode.INodeBoolean c = stack.popBoolean();
    IExpressionNode.INodeBoolean b = stack.popBoolean();
    IExpressionNode.INodeBoolean a = stack.popBoolean();

    return create(a, b, c, d);
  }
  @FunctionalInterface
  public static interface IFuncBooleanBooleanBooleanBooleanToObject<R> {
    R apply(boolean param1Boolean1, boolean param1Boolean2, boolean param1Boolean3, boolean param1Boolean4); }
  public FuncBooleanBooleanBooleanBooleanToObject create(IExpressionNode.INodeBoolean argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC, IExpressionNode.INodeBoolean argD) {
    return new FuncBooleanBooleanBooleanBooleanToObject(argA, argB, argC, argD);
  }

  public class FuncBooleanBooleanBooleanBooleanToObject
    implements IExpressionNode.INodeObject<R>, IDependantNode, NodeFuncBase.IFunctionNode
  {
    public final IExpressionNode.INodeBoolean argA;
    public final IExpressionNode.INodeBoolean argB;

    public FuncBooleanBooleanBooleanBooleanToObject(IExpressionNode.INodeBoolean argA, IExpressionNode.INodeBoolean argB, IExpressionNode.INodeBoolean argC, IExpressionNode.INodeBoolean argD) {
      this.argA = argA;
      this.argB = argB;
      this.argC = argC;
      this.argD = argD;
    }
    public final IExpressionNode.INodeBoolean argC;
    public final IExpressionNode.INodeBoolean argD;

    public Class<R> getType() {
      return NodeFuncBooleanBooleanBooleanBooleanToObject.this.returnType;
    }

    public R evaluate() {
      return NodeFuncBooleanBooleanBooleanBooleanToObject.this.function.apply(this.argA.evaluate(), this.argB.evaluate(), this.argC.evaluate(), this.argD.evaluate());
    }

    public IExpressionNode.INodeObject<R> inline() {
      if (!NodeFuncBooleanBooleanBooleanBooleanToObject.this.canInline)
      {
        return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncBooleanBooleanBooleanBooleanToObject(a, b, c, d), (a, b, c, d) -> new FuncBooleanBooleanBooleanBooleanToObject(a, b, c, d));
      }

      return (IExpressionNode.INodeObject<R>)NodeInliningHelper.tryInline((IExpressionNode)this, (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD, (a, b, c, d) -> new FuncBooleanBooleanBooleanBooleanToObject(a, b, c, d), (a, b, c, d) -> new NodeConstantObject(NodeFuncBooleanBooleanBooleanBooleanToObject.this.returnType, NodeFuncBooleanBooleanBooleanBooleanToObject.this.function.apply(a.evaluate(), b.evaluate(), c.evaluate(), d.evaluate())));
    }

    public void visitDependants(IDependancyVisitor visitor) {
      if (!NodeFuncBooleanBooleanBooleanBooleanToObject.this.canInline) {
        if (NodeFuncBooleanBooleanBooleanBooleanToObject.this.function instanceof IDependantNode) {
          visitor.dependOn((IDependantNode)NodeFuncBooleanBooleanBooleanBooleanToObject.this.function);
        } else {
          visitor.dependOnExplictly((IExpressionNode)this);
        }
      }
      visitor.dependOn(new IExpressionNode[] { (IExpressionNode)this.argA, (IExpressionNode)this.argB, (IExpressionNode)this.argC, (IExpressionNode)this.argD });
    }

    public String toString() {
      return NodeFuncBooleanBooleanBooleanBooleanToObject.this.stringFunction.apply(this.argA.toString(), this.argB.toString(), this.argC.toString(), this.argD.toString());
    }

    public NodeFuncBase getFunction() {
      return NodeFuncBooleanBooleanBooleanBooleanToObject.this;
    }

    public int hashCode() {
      return Objects.hash(new Object[] { this.argA, this.argB, this.argC, this.argD });
    }

    public boolean equals(Object obj) {
      if (obj == this) return true;
      if (obj == null || getClass() != obj.getClass()) {
        return false;
      }
      FuncBooleanBooleanBooleanBooleanToObject other = (FuncBooleanBooleanBooleanBooleanToObject)obj;
      return (Objects.equals(this.argA, other.argA) &&
        Objects.equals(this.argB, other.argB) &&
        Objects.equals(this.argC, other.argC) &&
        Objects.equals(this.argD, other.argD));
    }
  }
}
