package dragonshoard.core.expression;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.NodeTypes;
import dragonshoard.core.expression.node.func.NodeFuncBase;
import dragonshoard.core.expression.node.func.NodeFuncDoubleDoubleToDouble;
import dragonshoard.core.expression.node.value.NodeConstantDouble;

public class OptimizingInliningHelper {
    public static IExpressionNode tryOptimizedInline(IExpressionNode node) {
        if (!isDoubleMultiply(node)) {
            return null;
        }

        NodeFuncDoubleDoubleToDouble.FuncDoubleDoubleToDouble multiply =
                (NodeFuncDoubleDoubleToDouble.FuncDoubleDoubleToDouble) node;
        IExpressionNode.INodeDouble first = multiply.argA.inline();
        IExpressionNode.INodeDouble second = multiply.argB.inline();
        boolean hasConstant = false;

        if (first instanceof NodeConstantDouble) {
            if (second instanceof NodeConstantDouble) {
                return new NodeConstantDouble(first.evaluate() * second.evaluate());
            }
            hasConstant = true;
        } else if (second instanceof NodeConstantDouble) {
            IExpressionNode.INodeDouble temporary = first;
            first = second;
            second = temporary;
            hasConstant = true;
        }

        if (hasConstant) {
            if (isDoubleMultiply(second)) {
                NodeFuncDoubleDoubleToDouble.FuncDoubleDoubleToDouble nestedMultiply =
                        (NodeFuncDoubleDoubleToDouble.FuncDoubleDoubleToDouble) second;
                if (nestedMultiply.argA instanceof NodeConstantDouble) {
                    double firstConstant = first.evaluate();
                    double secondConstant = nestedMultiply.argA.evaluate();
                    return NodeTypes.DoubleFunctions.MUL.create(
                            new NodeConstantDouble(firstConstant * secondConstant), nestedMultiply.argB);
                }
            } else {
                return NodeTypes.DoubleFunctions.MUL.create(first, second);
            }
        }
        return null;
    }

    public static boolean isDoubleMultiply(IExpressionNode node) {
        if (node instanceof NodeFuncBase.IFunctionNode) {
            NodeFuncBase function = ((NodeFuncBase.IFunctionNode) node).getFunction();
            return function == NodeTypes.DoubleFunctions.MUL;
        }
        return false;
    }
}
