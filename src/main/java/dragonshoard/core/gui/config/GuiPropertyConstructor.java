package dragonshoard.core.gui.config;

@FunctionalInterface
public interface GuiPropertyConstructor {
  GuiProperty create(String paramString);
}
