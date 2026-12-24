package dragonshoard.core.gui.config;


import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import dragonshoard.api.core.BCLog;
import dragonshoard.core.expression.api.IVariableNode;

public class GuiPropertyBoolean
  extends GuiProperty
  implements IVariableNode.IVariableNodeBoolean
{
  private boolean value;

  public GuiPropertyBoolean(String name) {
    super(name);
  }

  public void set(boolean value) {
    this.value = value;
    GuiConfigManager.markDirty();
  }

  public boolean evaluate() {
    return this.value;
  }

  public JsonElement writeToJson() {
    return (JsonElement)new JsonPrimitive(Boolean.valueOf(this.value));
  }

  public void readFromJson(JsonElement json) {
    if (!json.isJsonPrimitive() || !json.getAsJsonPrimitive().isBoolean()) {
      BCLog.logger.warn("[lib.gui.config] Tried to read " + json + " as a boolean, but it wasn't!");
    } else {
      this.value = json.getAsBoolean();
    }
  }
}
