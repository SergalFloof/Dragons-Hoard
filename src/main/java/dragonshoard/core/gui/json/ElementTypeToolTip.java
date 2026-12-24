package dragonshoard.core.gui.json;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.GenericExpressionCompiler;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.gui.GuiElementToolTip;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.ITooltipElement;
import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.List;

public class ElementTypeToolTip
  extends ElementType
{
  public static final String NAME = "buildcraftlib:tooltip";
  public static final ElementTypeToolTip INSTANCE = new ElementTypeToolTip();

  private ElementTypeToolTip() {
    super("buildcraftlib:tooltip");
  }

  public IGuiElement deserialize0(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json) {
    ITooltipElement source;
    FunctionContext ctx = createContext(json);

    List<String> text = new ArrayList<>();
    String key = "text";
    boolean isExpression = false;
    if (json.properties.containsKey("expression") || json.properties.containsKey("expression[0]")) {
      key = "expression";
      isExpression = true;
    }
    if (json.properties.containsKey(key + "[0]")) {
      int i = 0;
      while (true) {
        String prop = json.properties.get(key + "[" + i + "]");
        if (prop == null) {
          break;
        }
        text.add(prop);
        i++;
      }
    } else {
      text.add(json.properties.getOrDefault(key, "ERROR: Text not given!"));
    }
    IExpressionNode.INodeBoolean visible = getEquationBool(json, "visible", ctx, true);

    if (isExpression) {
      List<IExpressionNode.INodeObject<String>> nodes = new ArrayList<>(text.size());
      try {
        for (String s : text) {
          nodes.add(GenericExpressionCompiler.compileExpressionString(s, ctx));
        }
      } catch (InvalidExpressionException e) {
        throw new JsonSyntaxException(e);
      }
      source = (list -> {
          if (visible.evaluate()) {
            String[] arr = new String[nodes.size()];
            for (int i = 0; i < arr.length; i++) {
              arr[i] = (String)((IExpressionNode.INodeObject)nodes.get(i)).evaluate();
            }
            list.add(ToolTip.createLocalized(arr));
          }
        });
    } else {
      ToolTip tooltip = ToolTip.createLocalized(text.<String>toArray(new String[0]));
      source = (list -> {
          if (visible.evaluate()) {
            list.add(tooltip);
          }
        });
    }

    inheritProperty(json, "pos[0]", "area[0]");
    inheritProperty(json, "pos[1]", "area[1]");
    inheritProperty(json, "size[0]", "area[2]");
    inheritProperty(json, "size[1]", "area[3]");

    IGuiArea area = resolveArea(json, "area", parent, ctx);
    return (IGuiElement)new GuiElementToolTip(gui, area, source);
  }
}
