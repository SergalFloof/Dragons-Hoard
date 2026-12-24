package buildcraft.lib.gui.json;

import dragonshoard.core.expression.FunctionContext;
import buildcraft.lib.json.JsonVariableObject;
import com.google.common.collect.ImmutableList;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.util.JsonUtils;

public class JsonGuiElement
  extends JsonVariableObject
{
  public final String name;
  public final String fullName;
  public final Map<String, String> properties = new LinkedHashMap<>();

  @Nullable
  public final JsonGuiIterator iterator;
  public final FunctionContext context;
  public final JsonObject json;
  private final Map<String, JsonGuiElement> types;

  private JsonGuiElement(String name, String fullName, FunctionContext context, JsonObject json, JsonGuiIterator.ResolvedIterator iter) {
    this.name = name;
    this.fullName = fullName;
    this.context = new FunctionContext(context);
    iter.putProperties(context, this.properties);
    this.json = json;
    this.iterator = null;
    this.types = new LinkedHashMap<>();
    if (json.has("variables") && json.get("variables").isJsonObject()) {
      putVariables(json.getAsJsonObject("variables"), this.context);
    }
    finaliseVariables();
  }

  public JsonGuiElement(JsonObject json, String name, String fullName, Map<String, JsonGuiElement> typeLookup, FunctionContext context) {
    try {
      this.json = json;
      this.name = name;
      this.fullName = fullName;
      this.context = new FunctionContext(context);
      this.types = typeLookup;

      String str = JsonUtils.func_151219_a(json, "type", null);
      if (str != null) {
        JsonGuiElement parent = typeLookup.get(str);
        if (parent != null) {
          this.properties.putAll(parent.properties);
        }
      }
      for (Map.Entry<String, JsonElement> entry : (Iterable<Map.Entry<String, JsonElement>>)json.entrySet()) {
        String key = entry.getKey();
        if ("type".equals(key) && this.properties.containsKey("type")) {
          continue;
        }
        JsonElement value = entry.getValue();
        putProperties(key, value);
      }
      if (json.has("iterator")) {
        this.iterator = new JsonGuiIterator(json.get("iterator"));
      } else {
        this.iterator = null;
        if (json.has("variables") && json.get("variables").isJsonObject()) {
          putVariables(json.getAsJsonObject("variables"), this.context);
        }
      }
      finaliseVariables();
    } catch (JsonSyntaxException jse) {
      throw new JsonSyntaxException("Failed to read element " + name, jse);
    }
  }

  private void putProperties(String key, JsonElement value) {
    if (value.isJsonPrimitive()) {
      this.properties.put(key, value.getAsString());
    } else if (value.isJsonArray()) {
      JsonArray array = value.getAsJsonArray();
      for (int i = 0; i < array.size(); i++) {
        putProperties(key + "[" + i + "]", array.get(i));
      }
    } else if (value.isJsonObject()) {
      JsonObject sub = value.getAsJsonObject();
      for (Map.Entry<String, JsonElement> entry : (Iterable<Map.Entry<String, JsonElement>>)sub.entrySet()) {
        putProperties(key + "." + (String)entry.getKey(), entry.getValue());
      }
    } else if (value.isJsonNull()) {
      this.properties.put(key, "null");
    }
  }

  public List<JsonGuiElement> iterate(FunctionContext fnCtx) {
    List<JsonGuiElement> list = new ArrayList<>();
    if (this.iterator == null) {
      list.add(this);
    } else {
      this.iterator.getClass(); JsonGuiIterator.ResolvedIterator resolvedIterator = new JsonGuiIterator.ResolvedIterator(this.iterator, fnCtx);
      if (resolvedIterator.start()) {
        do {
          JsonGuiElement elem = new JsonGuiElement(this.name, this.fullName, this.context, this.json, resolvedIterator);
          elem.types.putAll(this.types);
          elem.properties.putAll(this.properties);
          list.add(elem);
        } while (!resolvedIterator.iterate());
      }
    }
    return list;
  }

  public List<JsonGuiElement> getChildren(String subName) {
    JsonElement chElem = this.json.get(subName);
    if (chElem == null || !chElem.isJsonObject()) {
      return (List<JsonGuiElement>)ImmutableList.of();
    }
    JsonObject chObject = chElem.getAsJsonObject();
    List<JsonGuiElement> list = new ArrayList<>();

    for (Map.Entry<String, JsonElement> key : (Iterable<Map.Entry<String, JsonElement>>)chObject.entrySet()) {
      String chName = key.getKey();
      JsonElement value = key.getValue();
      list.add(getChildElement(chName, value));
    }
    return list;
  }

  public JsonGuiElement getChildElement(String childName, JsonElement elem) {
    JsonElement value = elem;
    if (!value.isJsonObject()) {
      throw new JsonSyntaxException("Expected an object, got " + value);
    }
    JsonObject childObject = value.getAsJsonObject();
    return new JsonGuiElement(childObject, childName, this.fullName + "." + childName, this.types, this.context);
  }

  public String toString() {
    return "JsonGuiElement[ " + this.properties + " ]";
  }

  public void printOut(Consumer<String> logger) {
    Consumer<String> log2 = s -> logger.accept("  " + s);
    logger.accept(this.name + ":");
    for (String key : this.properties.keySet())
      log2.accept(key + " = " + (String)this.properties.get(key));
  }
}
