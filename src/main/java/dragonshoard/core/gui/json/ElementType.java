package dragonshoard.core.gui.json;

import dragonshoard.api.core.BCLog;
import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.GenericExpressionCompiler;
import dragonshoard.core.expression.InternalCompiler;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeTypes;
import dragonshoard.core.expression.node.value.NodeConstantBoolean;
import dragonshoard.core.expression.node.value.NodeConstantDouble;
import dragonshoard.core.expression.node.value.NodeConstantLong;
import dragonshoard.core.gui.GuiElementSimple;
import dragonshoard.core.gui.IContainingElement;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.elem.GuiElementContainerResizing;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;

public abstract class ElementType
{
  public final String name;

  public ElementType(String name) {
    this.name = name;
  }

  protected abstract IGuiElement deserialize0(BuildCraftJsonGui paramBuildCraftJsonGui, IGuiPosition paramIGuiPosition, JsonGuiInfo paramJsonGuiInfo, JsonGuiElement paramJsonGuiElement);

  public final IGuiElement deserialize(
	        BuildCraftJsonGui gui,
	        IGuiPosition parent,
	        JsonGuiInfo info,
	        JsonGuiElement json
	) {
	    IGuiElement element = deserialize0(gui, parent, info, json);

	    if (element instanceof GuiElementSimple simple) {
	        simple.name = json.fullName;
	    }

	    gui.context.putConstant(
	            json.fullName + ".pos",
	            IGuiPosition.class,
	            element
	    );

	    gui.context.putConstant(
	            json.fullName + ".area",
	            IGuiArea.class,
	            element
	    );

	    gui.varData.addNodes(json.createTickableNodes());

	    IContainingElement container;

	    if (element instanceof IContainingElement containingElement) {
	        container = containingElement;
	    } else {
	        GuiElementContainerResizing resizingContainer =
	                new GuiElementContainerResizing(gui, element);

	        resizingContainer.getChildElements().add(element);
	        container = resizingContainer;
	    }

	    List<IGuiElement> children = new ArrayList<>();

	    addChildren(
	            gui,
	            container.getChildElementPosition(),
	            info,
	            json,
	            "children",
	            children::add
	    );

	    if (json.json.has("help") && !(this instanceof ElementTypeHelp)) {
	        addType(
	                gui,
	                parent,
	                info,
	                json,
	                "help",
	                children::add,
	                ElementTypeHelp.INSTANCE
	        );
	    }

	    if (json.json.has("tooltip") && !(this instanceof ElementTypeToolTip)) {
	        addType(
	                gui,
	                parent,
	                info,
	                json,
	                "tooltip",
	                children::add,
	                ElementTypeToolTip.INSTANCE
	        );
	    }

	    if (!children.isEmpty()) {
	        container.getChildElements().addAll(children);
	        container.calculateSizes();
	    }

	    return (IGuiElement) container;
	}

  protected static void addChildren(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json, String subName, Consumer<IGuiElement> to) {
    List<JsonGuiElement> children = json.getChildren(subName);
    for (JsonGuiElement child : children) {
      for (JsonGuiElement c : child.iterate(child.context)) {
        String typeName = c.properties.get("type");
        ElementType type = JsonGuiTypeRegistry.TYPES.get(typeName);
        if (type == null) {
          BCLog.logger.warn("Unknown type " + typeName); continue;
        }
        to.accept(type.deserialize(gui, parent, info, c));
      }
    }
  }

  protected static void addType(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json, String subName, Consumer<IGuiElement> to, ElementType type) {
    JsonGuiElement ch = json.getChildElement(subName, json.json.get(subName));
    if (!ch.properties.containsKey("area") && !ch.properties.containsKey("area[0]") &&
      !ch.properties.containsKey("pos[0]")) {
      ch.properties.put("area", json.fullName + ".area");
    }
    to.accept(type.deserialize(gui, parent, info, ch));
  }

  public static FunctionContext createContext(JsonGuiElement json) {
    FunctionContext ctx = json.context;

    ctx = new FunctionContext(ctx);

    Set<String> args = new HashSet<>();

    for (String key : json.properties.keySet()) {
      if (key.startsWith("args.")) {
        String argName = key.substring("args.".length());
        args.add(argName);
        String value = json.properties.get(key);
        try {
          IExpressionNode node = InternalCompiler.compileExpression(value, ctx);
          ctx.putVariable(argName, (IExpressionNode)NodeTypes.createConstantNode(node));
        } catch (InvalidExpressionException e) {

          BCLog.logger.info("Failed to compile expression for " + key + " because " + e.getMessage());
        }
      }
    }

    for (String key : json.properties.keySet()) {
      if (key.contains(".") || key.contains("[")) {
        continue;
      }
      String value = json.properties.get(key);
      try {
        IExpressionNode node = InternalCompiler.compileExpression(value, ctx);
        ctx.putVariable(key, (IExpressionNode)NodeTypes.createConstantNode(node));
      } catch (InvalidExpressionException invalidExpressionException) {}
    }

    return ctx;
  }

  public static void inheritProperty(JsonGuiElement json, String from, String to) {
    if (!json.properties.containsKey(to) && json.properties.containsKey(from)) {
      json.properties.put(to, json.properties.get(from));
    }
  }

  public static String resolveEquation(JsonGuiElement json, String member, FunctionContext ctx) {
    String eqn = json.properties.get(member);
    if (eqn == null) {
      return null;
    }
    try {
      return (String)GenericExpressionCompiler.compileExpressionString(eqn, ctx).evaluate();
    } catch (InvalidExpressionException iee) {
      throw new JsonSyntaxException(iee);
    }
  }

  public static int resolveEquationInt(JsonGuiElement json, String member, FunctionContext ctx) {
    return (int)getEquationLong(json, member, ctx).evaluate();
  }

  public static IExpressionNode.INodeLong getEquationLong(JsonGuiElement json, String member, FunctionContext ctx) {
    String eqn = json.properties.get(member);
    if (eqn == null) {
      return (IExpressionNode.INodeLong)NodeConstantLong.ZERO;
    }
    try {
      return GenericExpressionCompiler.compileExpressionLong(eqn, ctx);
    } catch (InvalidExpressionException iee) {
      throw new JsonSyntaxException(iee);
    }
  }

  public static double resolveEquationDouble(JsonGuiElement json, String member, FunctionContext ctx) {
    return getEquationDouble(json, member, ctx).evaluate();
  }

  public static IExpressionNode.INodeDouble getEquationDouble(JsonGuiElement json, String member, FunctionContext ctx) {
    String eqn = json.properties.get(member);
    if (eqn == null) {
      return (IExpressionNode.INodeDouble)NodeConstantDouble.ZERO;
    }
    try {
      return GenericExpressionCompiler.compileExpressionDouble(eqn, ctx);
    } catch (InvalidExpressionException iee) {
      throw new JsonSyntaxException(iee);
    }
  }

  public static boolean resolveEquationBool(JsonGuiElement json, String member, FunctionContext ctx, boolean _default) {
    return getEquationBool(json, member, ctx, _default).evaluate();
  }

  public static IExpressionNode.INodeBoolean getEquationBool(JsonGuiElement json, String member, FunctionContext ctx, boolean _default) {
    String eqn = json.properties.get(member);
    if (eqn == null) {
      return (IExpressionNode.INodeBoolean)NodeConstantBoolean.of(_default);
    }
    try {
      return GenericExpressionCompiler.compileExpressionBoolean(eqn, ctx);
    } catch (InvalidExpressionException iee) {
      throw new JsonSyntaxException(iee);
    }
  }

  public static IGuiPosition resolvePosition(JsonGuiElement json, String name, IGuiPosition parent, FunctionContext ctx) {
    String eqn = json.properties.get(name);
    if (eqn == null) {
      IExpressionNode.INodeDouble x = getEquationDouble(json, name + "[0]", ctx);
      IExpressionNode.INodeDouble y = getEquationDouble(json, name + "[1]", ctx);
      return IGuiPosition.create((DoubleSupplier)x, (DoubleSupplier)y).offset(parent);
    }
    try {
      return (IGuiPosition)GenericExpressionCompiler.compileExpressionObject(IGuiPosition.class, eqn, ctx).evaluate();
    } catch (InvalidExpressionException e) {
      throw new JsonSyntaxException("Failed to resolve a position for " + json.fullName, e);
    }
  }

  public static IGuiArea resolveArea(JsonGuiElement json, String name, IGuiPosition parent, FunctionContext ctx) {
    String eqn = json.properties.get(name);
    if (eqn == null) {
      IExpressionNode.INodeDouble x = getEquationDouble(json, name + "[0]", ctx);
      IExpressionNode.INodeDouble y = getEquationDouble(json, name + "[1]", ctx);
      IExpressionNode.INodeDouble w = getEquationDouble(json, name + "[2]", ctx);
      IExpressionNode.INodeDouble h = getEquationDouble(json, name + "[3]", ctx);
      return IGuiArea.create((DoubleSupplier)x, (DoubleSupplier)y, (DoubleSupplier)w, (DoubleSupplier)h).offset(parent);
    }
    try {
      return (IGuiArea)GenericExpressionCompiler.compileExpressionObject(IGuiArea.class, eqn, ctx).evaluate();
    } catch (InvalidExpressionException e) {
      throw new JsonSyntaxException("Failed to resolve an area for " + json.fullName, e);
    }
  }

  public static SrcTexture resolveTexture(JsonGuiInfo fallback, JsonGuiElement json, String memberPrefix) {
    String origin;
    int texSize;
    if (json.properties.containsKey(memberPrefix + ".texture")) {
      origin = json.properties.get(memberPrefix + ".texture");
      texSize = 256;
    } else if (json.properties.containsKey(memberPrefix + ".sprite")) {
      origin = json.properties.get(memberPrefix + ".sprite");
      texSize = 16;
    } else {
      origin = fallback.defaultTexture;
      texSize = 256;
    }
    return new SrcTexture(origin, texSize);
  }

  public static class SrcTexture {
    public final String origin;
    public final int texSize;

    public SrcTexture(String origin, int texSize) {
      this.origin = origin;
      this.texSize = texSize;
    }
  }
}
