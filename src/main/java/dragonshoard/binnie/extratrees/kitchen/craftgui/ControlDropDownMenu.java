package dragonshoard.binnie.extratrees.kitchen.craftgui;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.minecraft.MinecraftGUI;
import dragonshoard.forestry.core.gui.window.Panel;

public class ControlDropDownMenu extends Panel {
	public boolean stayOpenOnChildClick;

	public ControlDropDownMenu(final IWidget parent, final int x, final int y, final int width, final int height) {
		super(parent, x, y, width, 2, MinecraftGUI.PanelType.GRAY);
		this.stayOpenOnChildClick = false;
		this.addAttribute(Attribute.CAN_FOCUS);
	}
}
