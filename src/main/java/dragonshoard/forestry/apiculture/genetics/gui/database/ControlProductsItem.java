package dragonshoard.forestry.apiculture.genetics.gui.database;

import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.listbox.ControlList;
import dragonshoard.forestry.core.gui.controls.listbox.ControlOption;
import dragonshoard.forestry.core.gui.database.DatabaseConstants;
import dragonshoard.forestry.core.gui.geometry.CraftGUIUtil;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.forestry.core.utils.Translator;

import java.text.DecimalFormat;

public class ControlProductsItem extends ControlOption<ControlProductsBox.Product> {
	private final ControlItemDisplay item;

	public ControlProductsItem(ControlList<ControlProductsBox.Product> controlList, ControlProductsBox.Product value, int y) {
		super(controlList, value, y);
		(item = new ControlItemDisplay(this, 4, 4)).setTooltip();
		ControlText textWidget = new ControlTextCentered(this, 2, "");
		CraftGUIUtil.moveWidget(textWidget, new Point(12, 0));
		item.setItemStack(value.getItem());
		int time = (int) (55000.0 / value.getChance());
		int seconds = time / 20;
		int minutes = seconds / 60;
		int hours = minutes / 60;
		DecimalFormat df = new DecimalFormat("#.0");

		if (hours > 1) {
			textWidget.setValue(Translator.translateToLocalFormatted(DatabaseConstants.BEE_CONTROL_KEY + ".time.hours", df.format(hours)));
		} else if (minutes > 1) {
			textWidget.setValue(Translator.translateToLocalFormatted(DatabaseConstants.BEE_CONTROL_KEY + ".time.min", df.format(minutes)));
		} else {
			textWidget.setValue(Translator.translateToLocalFormatted(DatabaseConstants.BEE_CONTROL_KEY + ".time.sec", df.format(seconds)));
		}
	}
}
