package dragonshoard.core.gui.config;


import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import dragonshoard.api.core.BCLog;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.NodeTypes;

import java.util.Map;
import java.util.TreeMap;

class GuiConfigEntry
{
  final String name;
  final Map<String, GuiProperty> typeToProperty = new TreeMap<>();

  GuiConfigEntry(String name) {
    this.name = name;
  }

  GuiProperty getOrAdd(IExpressionNode value) {
    String type = NodeTypes.getName(NodeTypes.getType(value));
    GuiProperty prop = this.typeToProperty.get(type);
    if (prop == null) {
      GuiPropertyConstructor constructor = GuiConfigManager.customGuiProperties.get(type);
      if (constructor == null) {
        throw new IllegalArgumentException("No support for '" + type + "' has been added!\n\tSupported types are: " + GuiConfigManager.customGuiProperties
            .keySet());
      }
      prop = constructor.create(this.name);
      prop.set(value);
      this.typeToProperty.put(type, prop);
      GuiConfigManager.markDirty();
    }
    return prop;
  }

  JsonObject writeToJson() {
    JsonObject json = new JsonObject();
    for (Map.Entry<String, GuiProperty> entry : this.typeToProperty.entrySet()) {
      json.add(entry.getKey(), ((GuiProperty)entry.getValue()).writeToJson());
    }
    return json;
  }

  void readFromJson(JsonObject json) {
    for (Map.Entry<String, JsonElement> entry : (Iterable<Map.Entry<String, JsonElement>>)json.entrySet()) {
      String type = entry.getKey();
      JsonElement elem = entry.getValue();
      Class<?> clazz = NodeTypes.getType(type);
      if (clazz == null) {
        BCLog.logger.warn("[lib.gui.config] Unknown NodeType '" + type + "' - must be one of " +
            NodeTypes.getValidTypeNames());
        continue;
      }
      GuiProperty current = this.typeToProperty.get(type);
      if (current == null) {
        current = getOrAdd((IExpressionNode)NodeTypes.makeVariableNode(clazz, this.name));
      }
      current.readFromJson(elem);
    }
  }
}
