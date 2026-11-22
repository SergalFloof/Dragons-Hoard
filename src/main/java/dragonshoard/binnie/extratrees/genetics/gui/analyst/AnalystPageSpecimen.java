package dragonshoard.binnie.extratrees.genetics.gui.analyst;

import dragonshoard.binnie.core.api.gui.IArea;
import dragonshoard.binnie.core.api.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.core.gui.controls.ControlIndividualDisplay;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.genetics.api.analyst.AnalystConstants;
import net.minecraft.util.text.TextFormatting;

public class AnalystPageSpecimen extends Control implements ITitledWidget {
	public AnalystPageSpecimen(IWidget parent, IArea area, IButterfly ind) {
		super(parent, area);
		setColor(3355443);
		int y = 4;
		new ControlTextCentered(this, y, TextFormatting.UNDERLINE + getTitle()).setColor(getColor());
		y += 12;
		int w = Math.round((getWidth() - 16) * ind.getSize());
		new ControlIndividualDisplay(this, (getWidth() - w) / 2, y + (getWidth() - w) / 2, w, ind);
	}

	@Override
	public String getTitle() {
		return Translator.translateToLocal(AnalystConstants.SPECIMEN_KEY + ".title");
	}
}
