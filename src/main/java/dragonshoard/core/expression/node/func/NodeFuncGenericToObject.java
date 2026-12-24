package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeConstantObject;

public class NodeFuncGenericToObject<T>
  extends NodeFuncGeneric
  implements INodeFunc.INodeFuncObject<T>
{
  protected final IExpressionNode.INodeObject<T> node;

  public NodeFuncGenericToObject(IExpressionNode.INodeObject<T> node, Class<?>[] types, IVariableNode[] nodes) {
    super((IExpressionNode)node, types, nodes);
    this.node = node;
  }

  public IExpressionNode.INodeObject<T> getNode(INodeStack stack) throws InvalidExpressionException {
    return new FuncObject(popArgs(stack));
  }

  public Class<T> getType() {
    return this.node.getType();
  }

  protected class FuncObject extends NodeFuncGeneric.Func implements IExpressionNode.INodeObject<T> {
    public FuncObject(IExpressionNode[] argsIn) {
      super(argsIn);
    }

    public Class<T> getType() {
      return NodeFuncGenericToObject.this.node.getType();
    }

    public T evaluate() {
      setupEvaluate(this.realArgs);
      return (T)NodeFuncGenericToObject.this.node.evaluate();
    }

    public IExpressionNode.INodeObject<T> inline() {
      IExpressionNode[] newArgs = new IExpressionNode[this.realArgs.length];
      NodeFuncGeneric.InlineType type = setupInline(newArgs);
      if (type == NodeFuncGeneric.InlineType.FULL) {
        setupEvaluate(newArgs);
        return (IExpressionNode.INodeObject<T>)new NodeConstantObject(getType(), NodeFuncGenericToObject.this.node.evaluate());
      }  if (type == NodeFuncGeneric.InlineType.PARTIAL) {
        return new FuncObject(newArgs);
      }
      return this;
    }
  }
}
