package dragonshoard.core.gui.json;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.gui.statement.GuiElementStatementSource;
import dragonshoard.core.statements.StatementContext;

import com.google.gson.JsonSyntaxException;

public class ElementTypeStatementSource
  extends ElementType {
  public static final String NAME = "buildcraftlib:statement/source";
  public static final ElementTypeStatementSource INSTANCE = new ElementTypeStatementSource();

  private ElementTypeStatementSource() {
    super("buildcraftlib:statement/source");
  }

  public IGuiElement deserialize0(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json) {
    FunctionContext ctx = createContext(json);

    String source = json.properties.get("source");

    StatementContext<?> ctxSource = (StatementContext)gui.properties.get(source, StatementContext.class);

    String side = json.properties.get("side");
    String style = json.properties.get("style");
    if (style == null || "flat".equals(style)) {
      return (IGuiElement)new GuiElementStatementSource(gui, !"right".equals(side), ctxSource);
    }

    throw new JsonSyntaxException("Unknown style '" + style + "'");
  }
}
