package dragonshoard.core.gui.button;

public interface IButtonClickEventTrigger {
  void registerListener(IButtonClickEventListener paramIButtonClickEventListener);

  void removeListener(IButtonClickEventListener paramIButtonClickEventListener);

  void notifyButtonClicked(int paramInt);

  boolean isButtonActive();
}
