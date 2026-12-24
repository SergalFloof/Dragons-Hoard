package dragonshoard.core.gui.config;


import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import dragonshoard.api.core.BCLog;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.IVariableNode;

import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

class GuiConfigSet
{
  final Map<String, GuiConfigEntry> properties = new TreeMap<>();

  IVariableNode getOrAddProperty(String name, IExpressionNode value) {
    return ((GuiConfigEntry)this.properties.computeIfAbsent(name, GuiConfigEntry::new)).getOrAdd(value);
  }

  JsonObject writeToJson() {
    JsonObject json = new JsonObject();
    for (Map.Entry<String, GuiConfigEntry> entry : this.properties.entrySet()) {
      String name = entry.getKey();
      GuiConfigEntry value = entry.getValue();
      json.add(name, (JsonElement)value.writeToJson());
    }
    return json;
  }

  void readFromJson(JsonObject json) {
    for (Map.Entry<String, JsonElement> entry : (Iterable<Map.Entry<String, JsonElement>>)json.entrySet()) {
      String name = entry.getKey();
      GuiConfigEntry guiEntry = this.properties.get(name);
      if (guiEntry == null) {
        guiEntry = new GuiConfigEntry(name);
        this.properties.put(name, guiEntry);
      }
      JsonElement elem = entry.getValue();
      if (!elem.isJsonObject()) {
        BCLog.logger.warn("[lib.gui.config] Found a non-object element in '" + name + "'");
        continue;
      }
      guiEntry.readFromJson(elem.getAsJsonObject());
    }
  }
}
