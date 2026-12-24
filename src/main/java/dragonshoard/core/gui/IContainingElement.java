package dragonshoard.core.gui;

import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.gui.help.ElementHelpInfo;

import java.util.ArrayList;
import java.util.List;

public interface IContainingElement
  extends IInteractionElement
{
  List<IGuiElement> getChildElements();

  default IGuiPosition getChildElementPosition() {
    return (IGuiPosition)this;
  }

  default void calculateSizes() {}

  default void addToolTips(List<ToolTip> tooltips) {
    for (IGuiElement elem : getChildElements()) {
      elem.addToolTips(tooltips);
    }
  }

  default void addHelpElements(List<ElementHelpInfo.HelpPosition> elements) {
    for (IGuiElement elem : getChildElements()) {
      elem.addHelpElements(elements);
    }
  }

  default List<IGuiElement> getThisAndChildrenAt(double x, double y) {
    List<IGuiElement> list = new ArrayList<>();
    if (contains(x, y)) {
      list.add(this);
      for (IGuiElement elem : getChildElements()) {
        list.addAll(elem.getThisAndChildrenAt(x, y));
      }
    }
    return list;
  }

  default void onMouseClicked(int button) {
    for (IGuiElement elem : getChildElements()) {
      if (elem instanceof IInteractionElement) {
        ((IInteractionElement)elem).onMouseClicked(button);
      }
    }
  }

  default void onMouseReleased(int button) {
    for (IGuiElement elem : getChildElements()) {
      if (elem instanceof IInteractionElement) {
        ((IInteractionElement)elem).onMouseReleased(button);
      }
    }
  }

  default void onMouseDragged(int button, long ticksSinceClick) {
    for (IGuiElement elem : getChildElements()) {
      if (elem instanceof IInteractionElement) {
        ((IInteractionElement)elem).onMouseDragged(button, ticksSinceClick);
      }
    }
  }

  default boolean onKeyPress(char typedChar, int keyCode) {
    boolean action = false;
    for (IGuiElement elem : getChildElements()) {
      if (elem instanceof IInteractionElement) {
        action |= ((IInteractionElement)elem).onKeyPress(typedChar, keyCode);
      }
    }
    return action;
  }
}
