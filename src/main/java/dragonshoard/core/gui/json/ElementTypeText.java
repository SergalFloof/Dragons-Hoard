package dragonshoard.core.gui.json;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.GenericExpressionCompiler;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeConstantObject;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.elem.GuiElementText;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.util.LocaleUtil;

import com.google.gson.JsonSyntaxException;
import java.util.function.Supplier;

public class ElementTypeText extends ElementType {
  public static final String NAME = "buildcraftlib:text";
  public static final ElementTypeText INSTANCE = new ElementTypeText();

  private ElementTypeText() {
    super("buildcraftlib:text");
  }

  public IGuiElement deserialize0(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json) {
    IExpressionNode.INodeObject<String> text;
    int colour;
    FunctionContext ctx = createContext(json);

    IGuiPosition pos = resolvePosition(json, "pos", parent, ctx);

    String prop;

    if ((prop = json.properties.get("text")) != null) {
    	String localized = LocaleUtil.localize(prop);
    	text = new NodeConstantObject(String.class, localized);
    } else if ((prop = json.properties.get("expression")) != null) {
      try {
        text = GenericExpressionCompiler.compileExpressionString(prop, ctx);
      } catch (InvalidExpressionException e) {
        throw new JsonSyntaxException("Invalid expression for '" + json.name + "'", e);
      }
    } else {
      throw new JsonSyntaxException("Require either 'text' or 'expression'!");
    }

    if (json.properties.containsKey("colour")) {
      colour = resolveEquationInt(json, "colour", ctx);
    } else {
      colour = resolveEquationInt(json, "color", ctx);
    }
    GuiElementText element = new GuiElementText(gui, pos, (Supplier)text, colour);
    element.setCentered("true".equals(json.properties.get("centered")));
    element.setDropShadow("true".equals(json.properties.get("shadow")));
    element.setForeground("true".equals(json.properties.get("foreground")));
    return (IGuiElement)element;
  }
}
