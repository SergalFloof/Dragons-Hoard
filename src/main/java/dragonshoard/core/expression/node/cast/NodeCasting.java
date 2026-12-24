package dragonshoard.core.expression.node.cast;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.NodeStack;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.INodeFunc;
import dragonshoard.core.expression.api.INodeStack;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeTypes;
import java.util.Collections;

public class NodeCasting
{
  public static IExpressionNode.INodeObject<String> castToString(IExpressionNode node) {
    if (node instanceof IExpressionNode.INodeObject && (
      (IExpressionNode.INodeObject)node).getType() == String.class) {
      return (IExpressionNode.INodeObject<String>)node;
    }

    return new NodeCastToString(node);
  }

  public static INodeFunc.INodeFuncObject<String> castToString(final INodeFunc func) {
    if (func instanceof INodeFunc.INodeFuncObject && (
      (INodeFunc.INodeFuncObject)func).getType() == String.class) {
      return (INodeFunc.INodeFuncObject<String>)func;
    }

    return new INodeFunc.INodeFuncObject<String>()
      {
        public Class<String> getType() {
          return String.class;
        }

        public IExpressionNode.INodeObject<String> getNode(INodeStack stack) throws InvalidExpressionException {
          return new NodeCastToString(func.getNode(stack));
        }
      };
  }

  public static IExpressionNode.INodeDouble castToDouble(IExpressionNode node) throws InvalidExpressionException {
    if (node instanceof IExpressionNode.INodeDouble) {
      return (IExpressionNode.INodeDouble)node;
    }
    Class<?> type = NodeTypes.getType(node);
    FunctionContext ctx = NodeTypes.getContext(type);
    if (ctx == null) {
      throw new InvalidExpressionException("Cannot cast " + node + " to a double!");
    }
    INodeFunc func = ctx.getFunction("(double)", Collections.singletonList(type));
    if (func == null || NodeTypes.getType(func) != double.class) {
      throw new InvalidExpressionException("Cannot cast " + node + " to a double!");
    }
    return (IExpressionNode.INodeDouble)func.getNode((INodeStack)new NodeStack(new IExpressionNode[] { node }));
  }

  public static INodeFunc.INodeFuncDouble castToDouble(INodeFunc func) throws InvalidExpressionException {
    if (func instanceof INodeFunc.INodeFuncDouble) {
      return (INodeFunc.INodeFuncDouble)func;
    }
    Class<?> type = NodeTypes.getType(func);
    FunctionContext ctx = NodeTypes.getContext(type);
    if (ctx == null) {
      throw new InvalidExpressionException("Cannot cast " + func + " to a double!");
    }
    INodeFunc caster = ctx.getFunction("(double)", Collections.singletonList(type));
    if (caster == null || NodeTypes.getType(caster) != double.class) {
      throw new InvalidExpressionException("Cannot cast " + func + " to a double!");
    }
    return stack -> (IExpressionNode.INodeDouble)caster.getNode((INodeStack)new NodeStack(new IExpressionNode[] { func.getNode(stack) }));
  }

  public static IExpressionNode castToType(IExpressionNode node, Class<?> to) throws InvalidExpressionException {
    Class<?> from = NodeTypes.getType(node);
    if (from == to) {
      return node;
    }
    FunctionContext castingContext = new FunctionContext(new FunctionContext[] { NodeTypes.getContext(from), NodeTypes.getContext(to) });

    INodeFunc caster = castingContext.getFunction("(" + NodeTypes.getName(to) + ")", Collections.singletonList(from));
    if (caster == null) {
      if (to == String.class) {
        return (IExpressionNode)new NodeCastToString(node);
      }
      throw new InvalidExpressionException("Cannot cast from " +
          NodeTypes.getName(from) + " to " + NodeTypes.getName(to));
    }
    NodeStack stack = new NodeStack(new IExpressionNode[] { node });
    stack.setRecorder(Collections.singletonList(from), caster);
    IExpressionNode casted = caster.getNode((INodeStack)stack);
    stack.checkAndRemoveRecorder();
    Class<?> actual = NodeTypes.getType(casted);
    if (actual != to) {
      throw new IllegalStateException("The caster " + caster + " didn't produce the correct result! (Expected " + to + ", but got " + actual + ")");
    }

    return casted;
  }

  public static <T> IExpressionNode.INodeObject<T> castToObject(IExpressionNode node, Class<T> clazz) throws InvalidExpressionException {
    return (IExpressionNode.INodeObject<T>)castToType(node, clazz);
  }

  public static <T> INodeFunc.INodeFuncObject<T> castToObject(final INodeFunc func, final Class<T> to) throws InvalidExpressionException {
    Class<?> from = NodeTypes.getType(func);
    if (from == to) {
      return (INodeFunc.INodeFuncObject<T>)func;
    }
    FunctionContext castingContext = new FunctionContext(new FunctionContext[] { NodeTypes.getContext(from), NodeTypes.getContext(to) });

    final INodeFunc caster = castingContext.getFunction("(" + NodeTypes.getName(to) + ")", Collections.singletonList(from));
    if (caster == null) {
      if (to == String.class) {
        return (INodeFunc.INodeFuncObject)castToString(func);
      }
      throw new InvalidExpressionException("Cannot cast from " +
          NodeTypes.getName(from) + " to " + NodeTypes.getName(to));
    }
    return new INodeFunc.INodeFuncObject<T>() {
        @Override
        public IExpressionNode.INodeObject<T> getNode(INodeStack stack)
                throws InvalidExpressionException {
            IExpressionNode node = func.getNode(stack);
            IExpressionNode casted = caster.getNode(
                new NodeStack(new IExpressionNode[] { node })
            );
            return (IExpressionNode.INodeObject<T>) casted;
        }

        @Override
        public Class<T> getType() {
            return to;
        }
    };
  }
}
