package dragonshoard.core.expression.node.value;

import dragonshoard.core.expression.DefaultContexts;
import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.GenericExpressionCompiler;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.IVariableNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeTypes;

public class NodeStateful
  implements ITickableNode.Source
{
  public final String name;
  public final IVariableNode getter;
  public final IVariableNode variable;
  public final IVariableNode last;
  public final IVariableNode rounderValue;
  final IExpressionNode getterReal;
  final Class<?> nodeType;
  private IExpressionNode source;
  private IExpressionNode rounder;

  public NodeStateful(String name, Class<?> nodeType, IGetterFunc func) throws InvalidExpressionException {
    this.name = name;
    this.nodeType = nodeType;
    this.variable = NodeTypes.makeVariableNode(nodeType, name);
    this.last = NodeTypes.makeVariableNode(nodeType, name);
    this.rounderValue = NodeTypes.makeVariableNode(nodeType, name);
    this.getter = NodeTypes.makeVariableNode(nodeType, name);
    this.getterReal = func.createGetter(this.variable, this.last);
  }

  public void setSource(IExpressionNode source) {
    this.source = source;
  }

  public void setRounder(IExpressionNode rounder) throws InvalidExpressionException {
    this.rounder = NodeTypes.cast(rounder, this.nodeType);
  }
  public static interface IGetterFunc {
    IExpressionNode createGetter(IVariableNode param1IVariableNode1, IVariableNode param1IVariableNode2) throws InvalidExpressionException; }
  public Instance createTickable() {
    if (this.source == null) {
      throw new IllegalStateException("source has not been set yet!");
    }
    return new Instance();
  }

  public class Instance
    implements ITickableNode
  {
    public final IVariableNode storedVar = NodeTypes.makeVariableNode(NodeStateful.this.nodeType, NodeStateful.this.name);
    public final IVariableNode storedLast = NodeTypes.makeVariableNode(NodeStateful.this.nodeType, NodeStateful.this.name);

    public NodeStateful getContainer() {
      return NodeStateful.this;
    }

    public void refresh() {
      NodeStateful.this.last.set((IExpressionNode)this.storedLast);
      NodeStateful.this.variable.set((IExpressionNode)this.storedVar);
      NodeStateful.this.getter.set(NodeStateful.this.getterReal);
    }
    private Instance() {}

    public void tick() {
      refresh();

      this.storedLast.set((IExpressionNode)this.storedVar);

      this.storedVar.set(NodeStateful.this.source);

      if (NodeStateful.this.rounder != null) {
        NodeStateful.this.last.set((IExpressionNode)this.storedLast);
        NodeStateful.this.variable.set((IExpressionNode)this.storedVar);

        NodeStateful.this.rounderValue.set((IExpressionNode)NodeStateful.this.last);
        this.storedLast.set(NodeStateful.this.rounder);

        NodeStateful.this.rounderValue.set((IExpressionNode)NodeStateful.this.variable);
        this.storedVar.set(NodeStateful.this.rounder);
      }
    }
  }

  public enum GetterType implements IGetterFunc {
    USE_VAR
    {
      public IExpressionNode createGetter(IVariableNode variable, IVariableNode last) throws InvalidExpressionException
      {
        return (IExpressionNode)variable;
      }
    },
    USE_LAST
    {
      public IExpressionNode createGetter(IVariableNode variable, IVariableNode last) throws InvalidExpressionException
      {
        return (IExpressionNode)last;
      }
    },
    INTERPOLATE_PARTIAL_TICKS
    {
      public IExpressionNode createGetter(IVariableNode variable, IVariableNode last) throws InvalidExpressionException
      {
        Class<?> type = NodeTypes.getType((IExpressionNode)variable);
        if (type == double.class) {
          IExpressionNode.INodeDouble v = (IExpressionNode.INodeDouble)variable;
          IExpressionNode.INodeDouble l = (IExpressionNode.INodeDouble)last;
          NodeVariableDouble nodeVariableDouble = DefaultContexts.RENDER_PARTIAL_TICKS;
          FunctionContext ctx = new FunctionContext();
          ctx.putVariable("v", (IExpressionNode)v);
          ctx.putVariable("l", (IExpressionNode)l);
          ctx.putVariable("p", (IExpressionNode)nodeVariableDouble);
          return (IExpressionNode)GenericExpressionCompiler.compileExpressionDouble("l * (1 - p) + (v * p)", ctx);
        }  if (type == long.class) {
          IExpressionNode.INodeLong v = (IExpressionNode.INodeLong)variable;
          IExpressionNode.INodeLong l = (IExpressionNode.INodeLong)last;
          NodeVariableDouble nodeVariableDouble = DefaultContexts.RENDER_PARTIAL_TICKS;

          FunctionContext ctx = new FunctionContext();
          ctx.putVariable("v", (IExpressionNode)v);
          ctx.putVariable("l", (IExpressionNode)l);
          ctx.putVariable("p", (IExpressionNode)nodeVariableDouble);
          return (IExpressionNode)GenericExpressionCompiler.compileExpressionLong("l + ( round( (v - l) * p ) )", ctx);
        }
        throw new InvalidExpressionException("Cannot create an interpolated value for " + type);
      }
    };
  }
}
