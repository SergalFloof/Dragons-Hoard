package dragonshoard.core.gui;

public interface IMenuElement
  extends IInteractionElement
{
  default boolean shouldFullyOverride() {
    return true;
  }
}
