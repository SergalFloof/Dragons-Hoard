package dragonshoard.arboretum.core.gui;

public class GuiId {
	private final int id;
	private final GuiType guiType;
	private final Class<? extends IGuiHandlerForestry> guiHandlerClass;

	GuiId(int id, GuiType guiType, Class<? extends IGuiHandlerForestry> guiHandlerClass) {
		this.id = id;
		this.guiType = guiType;
		this.guiHandlerClass = guiHandlerClass;
	}

	public GuiType getGuiType() {
		return guiType;
	}

	public Class<? extends IGuiHandlerForestry> getGuiHandlerClass() {
		return guiHandlerClass;
	}

	public int getId() {
		return id;
	}
}
