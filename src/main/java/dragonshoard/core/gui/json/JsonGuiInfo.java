package buildcraft.lib.gui.json;

import buildcraft.lib.client.model.ResourceLoaderContext;
import dragonshoard.core.expression.FunctionContext;
import buildcraft.lib.json.JsonVariableObject;
import buildcraft.lib.misc.JsonUtil;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;

public class JsonGuiInfo
  extends JsonVariableObject
{
  public final String sizeX;
  public final String sizeY;
  public final String defaultTexture;
  public final Map<String, JsonGuiElement> types = new HashMap<>();
  public final List<JsonGuiElement> elements = new ArrayList<>();

  public JsonGuiInfo(JsonObject json, FunctionContext fnCtx, ResourceLoaderContext loadHistory) {
    if (json.has("values")) {
      putVariables(JsonUtils.func_152754_s(json, "values"), fnCtx);
    }

    if (json.has("elements_below")) {
      JsonObject jElems = JsonUtils.func_152754_s(json, "elements_below");
      for (Map.Entry<String, JsonElement> entry : (Iterable<Map.Entry<String, JsonElement>>)jElems.entrySet()) {
        String name = entry.getKey();
        JsonObject obj = (JsonObject)entry.getValue();
        JsonGuiElement elem = new JsonGuiElement(obj, name, name, this.types, fnCtx);
        this.elements.addAll(elem.iterate(fnCtx));
      }
    }

    if (json.has("parent")) {
      String parent = JsonUtils.func_151200_h(json, "parent");
      ResourceLocation location = new ResourceLocation(parent + ".json");
      try (InputStreamReader reader = loadHistory.startLoading(location)) {
        JsonObject obj = (JsonObject)(new Gson()).fromJson(reader, JsonObject.class);
        JsonGuiInfo info = new JsonGuiInfo(obj, fnCtx, loadHistory);
        this.types.putAll(info.types);
        this.elements.addAll(info.elements);
        this.variables.putAll(info.variables);
      } catch (Exception e) {
        throw new JsonSyntaxException("Failed to load parent " + parent, e);
      } finally {
        loadHistory.finishLoading();
      }
    }

    if (json.has("variables")) {
      putVariables(JsonUtils.func_152754_s(json, "variables"), fnCtx);
    }

    if (json.has("size")) {
      JsonElement size = json.get("size");
      this.sizeX = size.getAsJsonArray().get(0).getAsString();
      this.sizeY = size.getAsJsonArray().get(1).getAsString();
    } else {
      throw new JsonSyntaxException("Expected size as an array!");
    }
    this.defaultTexture = JsonUtil.getAsString(json.get("texture"));
    if (json.has("types")) {
      JsonObject jTypes = JsonUtils.func_152754_s(json, "types");
      for (Map.Entry<String, JsonElement> entry : (Iterable<Map.Entry<String, JsonElement>>)jTypes.entrySet()) {
        String name = entry.getKey();
        JsonObject obj = (JsonObject)entry.getValue();
        this.types.put(name, new JsonGuiElement(obj, name, name, this.types, fnCtx));
      }
    }
    if (json.has("elements")) {
      JsonObject jElems = JsonUtils.func_152754_s(json, "elements");
      for (Map.Entry<String, JsonElement> entry : (Iterable<Map.Entry<String, JsonElement>>)jElems.entrySet()) {
        String name = entry.getKey();
        JsonObject obj = (JsonObject)entry.getValue();
        JsonGuiElement elem = new JsonGuiElement(obj, name, name, this.types, fnCtx);
        this.elements.addAll(elem.iterate(fnCtx));
      }
    }
    finaliseVariables();
  }

  public void printOut(Consumer<String> logger) {
    logger.accept("size = [ " + this.sizeX + ", " + this.sizeY + " ]");
    logger.accept("defaultTexture = " + this.defaultTexture);
    logger.accept("types:");
    Consumer<String> log2 = s -> logger.accept("  " + s);
    for (JsonGuiElement elem : this.types.values()) {
      elem.printOut(log2);
    }

    logger.accept("elements:");
    for (JsonGuiElement elem : this.elements)
      elem.printOut(log2);
  }
}
