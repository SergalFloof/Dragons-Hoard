package dragonshoard.core.gui.json;

import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.gui.statement.GuiElementStatementParam;
import dragonshoard.core.statements.FullStatement;

import com.google.gson.JsonSyntaxException;

public class ElementTypeStatementParam
  extends ElementType
{
  public static final String NAME = "buildcraftlib:statement/parameter";
  public static final ElementTypeStatementParam INSTANCE = new ElementTypeStatementParam();

  private ElementTypeStatementParam() {
    super("buildcraftlib:statement/parameter");
  }

  public IGuiElement deserialize0(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json) {
    String source;
    FunctionContext ctx = createContext(json);

    if (!json.properties.containsKey("size[0]")) {
      json.properties.put("size[0]", "18");
    }
    if (!json.properties.containsKey("size[1]")) {
      json.properties.put("size[1]", "18");
    }

    inheritProperty(json, "pos[0]", "area[0]");
    inheritProperty(json, "pos[1]", "area[1]");
    inheritProperty(json, "size[0]", "area[2]");
    inheritProperty(json, "size[1]", "area[3]");

    IGuiArea area = resolveArea(json, "area", parent, ctx);

    if (json.properties.containsKey("source")) {
      source = json.properties.get("source");
    } else {
      source = resolveEquation(json, "source_expression", ctx);
      if (source == null) {
        throw new JsonSyntaxException("Expected either 'source' or 'source_expression' for buildcraftlib:statement/parameter");
      }
    }

    boolean draw = !"false".equals(json.properties.get("draw"));

    int index = resolveEquationInt(json, "index", ctx);

    FullStatement<?> fullStatement = (FullStatement)gui.properties.get(source, FullStatement.class);
    IStatementContainer statementContainer = (IStatementContainer)gui.properties.get("statement.container", IStatementContainer.class);
    return (IGuiElement)new GuiElementStatementParam(gui, area, statementContainer, fullStatement, index, draw);
  }
}
