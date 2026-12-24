package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeConstantLong;

public class NodeFuncGenericToLong
  extends NodeFuncGeneric
  implements INodeFunc.INodeFuncLong
{
  private final IExpressionNode.INodeLong node;

  public NodeFuncGenericToLong(IExpressionNode.INodeLong node, Class<?>[] types, IVariableNode[] nodes) {
    super((IExpressionNode)node, types, nodes);
    this.node = node;
  }

  public IExpressionNode.INodeLong getNode(INodeStack stack) throws InvalidExpressionException {
    return new FuncLong(popArgs(stack));
  }

  private class FuncLong extends NodeFuncGeneric.Func implements IExpressionNode.INodeLong {
    public FuncLong(IExpressionNode[] argsIn) {
      super(argsIn);
    }

    public long evaluate() {
      setupEvaluate(this.realArgs);
      return NodeFuncGenericToLong.this.node.evaluate();
    }

    public IExpressionNode.INodeLong inline() {
      IExpressionNode[] newArgs = new IExpressionNode[this.realArgs.length];
      NodeFuncGeneric.InlineType type = setupInline(newArgs);
      if (type == NodeFuncGeneric.InlineType.FULL) {
        setupEvaluate(newArgs);
        return (IExpressionNode.INodeLong)new NodeConstantLong(NodeFuncGenericToLong.this.node.evaluate());
      }  if (type == NodeFuncGeneric.InlineType.PARTIAL) {
        return new FuncLong(newArgs);
      }
      return this;
    }
  }
}
