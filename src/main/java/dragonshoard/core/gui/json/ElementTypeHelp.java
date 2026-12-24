package dragonshoard.core.gui.json;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.help.DummyHelpElement;
import dragonshoard.core.gui.help.ElementHelpInfo;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import java.util.ArrayList;
import java.util.List;

public class ElementTypeHelp
  extends ElementType {
  public static final String NAME = "buildcraftlib:help";
  public static final ElementTypeHelp INSTANCE = new ElementTypeHelp();

  private ElementTypeHelp() {
    super("buildcraftlib:help");
  }

  public IGuiElement deserialize0(BuildCraftJsonGui gui, IGuiPosition parent, JsonGuiInfo info, JsonGuiElement json) {
    FunctionContext ctx = createContext(json);

    String title = json.properties.get("title");

    List<String> text = new ArrayList<>();
    if (json.properties.containsKey("text[0]")) {
      int i = 0;
      while (true) {
        String prop = json.properties.get("text[" + i + "]");
        if (prop == null) {
          break;
        }
        text.add(prop);
        i++;
      }
    } else {
      text.add(json.properties.getOrDefault("text", "ERROR: Help not given!"));
    }
    int colour = resolveEquationInt(json, "colour", ctx);
    ElementHelpInfo help = new ElementHelpInfo(title, colour, text.<String>toArray(new String[0]));

    inheritProperty(json, "pos[0]", "area[0]");
    inheritProperty(json, "pos[1]", "area[1]");
    inheritProperty(json, "size[0]", "area[2]");
    inheritProperty(json, "size[1]", "area[3]");

    IGuiArea area = resolveArea(json, "area", parent, ctx);
    return (IGuiElement)new DummyHelpElement(area, help);
  }
}
