package dragonshoard.core.gui.json;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.gui.statement.GuiElementStatement;
import dragonshoard.core.statements.FullStatement;
import dragonshoard.core.statements.StatementContext;

import com.google.gson.JsonSyntaxException;

public class ElementTypeStatementSlot
  extends ElementType {
  public static final String NAME = "buildcraftlib:statement/slot";
  public static final ElementTypeStatementSlot INSTANCE = new ElementTypeStatementSlot();

  private ElementTypeStatementSlot() {
    super("buildcraftlib:statement/slot");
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
        throw new JsonSyntaxException("Expected either 'source' or 'source_expression' for buildcraftlib:statement/slot");
      }
    }

    boolean draw = !"false".equals(json.properties.get("draw"));

    FullStatement<?> fullStatement = (FullStatement)gui.properties.get(source, FullStatement.class);
    if (fullStatement == null) {
      throw new JsonSyntaxException("Can't find a statement called '" + source + "'");
    }
    StatementContext<?> context = (StatementContext)gui.properties.get(source, StatementContext.class);
    return (IGuiElement)new GuiElementStatement(gui, area, fullStatement, context, draw);
  }
}
