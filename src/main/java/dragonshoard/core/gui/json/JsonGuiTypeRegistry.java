package dragonshoard.core.gui.json;


import dragonshoard.core.client.model.ResourceLoaderContext;
import dragonshoard.core.expression.DefaultContexts;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class JsonGuiTypeRegistry
{
  public static final Map<String, ElementType> TYPES = new HashMap<>();

  static {
    registerType(ElementTypeText.INSTANCE);
    registerType(ElementTypeHelp.INSTANCE);
    registerType(ElementTypeSlot.INSTANCE);
    registerType(ElementTypeSprite.INSTANCE);
    registerType(ElementTypeButton.INSTANCE);
    registerType(ElementTypeLedger.INSTANCE);
    registerType(ElementTypeToolTip.INSTANCE);
    registerType(ElementTypeContainer.INSTANCE);
    registerType(ElementTypeDrawnStack.INSTANCE);
    registerType(ElementTypeStatementSlot.INSTANCE);
    registerType(ElementTypeStatementParam.INSTANCE);
    registerType(ElementTypeStatementSource.INSTANCE);
  }

  public static void registerType(ElementType type) {
    TYPES.put(type.name, type);
  }

  public static void main(String[] args) throws IOException {
    JsonObject obj;
    String loc = "/assets/buildcraftbuilders/gui/filler.json";
    InputStream is = JsonGuiTypeRegistry.class.getResourceAsStream(loc);

    try (InputStreamReader isr = new InputStreamReader(is)) {
      obj = (JsonObject)(new Gson()).fromJson(isr, JsonObject.class);
    }

    JsonGuiInfo info = new JsonGuiInfo(obj, DefaultContexts.createWithAll(), new ResourceLoaderContext());
    info.printOut(System.out::println);
  }
}
