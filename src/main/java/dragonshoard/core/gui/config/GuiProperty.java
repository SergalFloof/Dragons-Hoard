package dragonshoard.core.gui.config;


import com.google.gson.JsonElement;

import dragonshoard.core.expression.api.IVariableNode;

public abstract class GuiProperty
  implements IVariableNode
{
  public final String name;
  public boolean isVisible;

  GuiProperty(String name) {
    this.name = name;
  }

  public abstract JsonElement writeToJson();

  public abstract void readFromJson(JsonElement paramJsonElement);

  public void setConstant(boolean isConst) {
    throw new UnsupportedOperationException("Cannot make config options constant!");
  }

  public boolean isConstant() {
    return false;
  }
}
