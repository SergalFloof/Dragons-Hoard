package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;

public class NodeFuncGenericToBoolean
  extends NodeFuncGeneric
  implements INodeFunc.INodeFuncBoolean
{
  protected final IExpressionNode.INodeBoolean node;

  public NodeFuncGenericToBoolean(IExpressionNode.INodeBoolean node, Class<?>[] types, IVariableNode[] nodes) {
    super((IExpressionNode)node, types, nodes);
    this.node = node;
  }

  public IExpressionNode.INodeBoolean getNode(INodeStack stack) throws InvalidExpressionException {
    return new FuncBoolean(popArgs(stack));
  }

  protected class FuncBoolean
    extends NodeFuncGeneric.Func implements IExpressionNode.INodeBoolean {
    public FuncBoolean(IExpressionNode[] argsIn) {
      super(argsIn);
    }

    public boolean evaluate() {
      setupEvaluate(this.realArgs);
      return NodeFuncGenericToBoolean.this.node.evaluate();
    }

    public IExpressionNode.INodeBoolean inline() {
      IExpressionNode[] newArgs = new IExpressionNode[this.realArgs.length];
      NodeFuncGeneric.InlineType type = setupInline(newArgs);
      if (type == NodeFuncGeneric.InlineType.FULL) {
        setupEvaluate(newArgs);
        return (IExpressionNode.INodeBoolean)NodeConstantBoolean.of(NodeFuncGenericToBoolean.this.node.evaluate());
      }  if (type == NodeFuncGeneric.InlineType.PARTIAL) {
        return new FuncBoolean(newArgs);
      }
      return this;
    }
  }
}
