package dragonshoard.core.expression.node.func;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeConstantDouble;

public class NodeFuncGenericToDouble
  extends NodeFuncGeneric
  implements INodeFunc.INodeFuncDouble
{
  protected final IExpressionNode.INodeDouble node;

  public NodeFuncGenericToDouble(IExpressionNode.INodeDouble node, Class<?>[] types, IVariableNode[] nodes) {
    super((IExpressionNode)node, types, nodes);
    this.node = node;
  }

  public IExpressionNode.INodeDouble getNode(INodeStack stack) throws InvalidExpressionException {
    return new FuncDouble(popArgs(stack));
  }

  protected class FuncDouble extends NodeFuncGeneric.Func implements IExpressionNode.INodeDouble {
    public FuncDouble(IExpressionNode[] argsIn) {
      super(argsIn);
    }

    public double evaluate() {
      setupEvaluate(this.realArgs);
      return NodeFuncGenericToDouble.this.node.evaluate();
    }

    public IExpressionNode.INodeDouble inline() {
      IExpressionNode[] newArgs = new IExpressionNode[this.realArgs.length];
      NodeFuncGeneric.InlineType type = setupInline(newArgs);
      if (type == NodeFuncGeneric.InlineType.FULL) {
        setupEvaluate(newArgs);
        return (IExpressionNode.INodeDouble)new NodeConstantDouble(NodeFuncGenericToDouble.this.node.evaluate());
      }  if (type == NodeFuncGeneric.InlineType.PARTIAL) {
        return new FuncDouble(newArgs);
      }
      return this;
    }
  }
}
