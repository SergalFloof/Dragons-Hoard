package dragonshoard.core.gui.button;

import dragonshoard.core.gui.pos.IGuiPosition;

public interface IButtonBehaviour
{
  public static final IButtonBehaviour DEFAULT = new IButtonBehaviour()
    {
      public void mousePressed(GuiAbstractButton button, int bkey) {
        button.active = true;
      }

      public void mouseReleased(GuiAbstractButton button, int bkey) {
        if (button.active) {
          button.active = false;
          if (button.contains((IGuiPosition)button.gui.mouse)) {
            button.notifyButtonClicked(bkey);
          }
        }
      }
    };

  public static final IButtonBehaviour TOGGLE = new IButtonBehaviour() { public void mouseReleased(GuiAbstractButton button, int bkey) {}

      public void mousePressed(GuiAbstractButton button, int bkey) {
        button.active = !button.active;
        button.notifyButtonClicked(bkey);
      } }
  ;

  void mousePressed(GuiAbstractButton paramGuiAbstractButton, int paramInt);

  static Radio createAndSetRadioButtons(GuiAbstractButton... buttons) {
    Radio radio = new Radio(buttons);
    for (GuiAbstractButton button : buttons) {
      button.setBehaviour(radio);
    }
    return radio;
  }

  void mouseReleased(GuiAbstractButton paramGuiAbstractButton, int paramInt);

  public static class Radio implements IButtonBehaviour { public final GuiAbstractButton[] buttons;

    public Radio(GuiAbstractButton... buttons) {
      this.buttons = buttons;
    }

    public void mousePressed(GuiAbstractButton button, int bkey) {
      for (GuiAbstractButton toDisable : this.buttons) {
        if (toDisable == button) {
          if (!button.active) {
            button.active = true;
          }
        } else {
          toDisable.active = false;
        }
      }
    }

    public void mouseReleased(GuiAbstractButton button, int bkey) {
      if (button.contains((IGuiPosition)button.gui.mouse))
        button.notifyButtonClicked(bkey);
    } }

}
