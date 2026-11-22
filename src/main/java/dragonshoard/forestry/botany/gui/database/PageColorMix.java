package dragonshoard.forestry.botany.gui.database;


import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.botany.core.BotanyCore;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.database.DatabaseConstants;
import dragonshoard.forestry.core.gui.database.DatabaseTab;
import dragonshoard.forestry.core.gui.database.PageAbstract;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.api.botany.genetics.IColorMix;
import dragonshoard.forestry.api.botany.genetics.IFlowerColor;

import java.util.ArrayList;
import java.util.List;

public class PageColorMix extends PageAbstract<IFlowerColor> {
	private final ControlText title;
	private final ControlColorMixBox list;

	public PageColorMix(IWidget parent, DatabaseTab tab) {
		super(parent, tab);
		title = new ControlTextCentered(this, 8, Translator.translateToLocal(DatabaseConstants.BOTANY_PAGES_KEY + ".color_further.title"));
		list = new ControlColorMixBox(this, 4, 20, 136, 152, ControlColorMixBox.Type.FURTHER);
	}

	@Override
	public void onValueChanged(IFlowerColor colour) {
		List<IColorMix> mixes = new ArrayList<>();
		for (IColorMix mix : BotanyCore.getFlowerRoot().getColorMixes(false)) {
			if (mix.getColorFirst() == colour || mix.getColorSecond() == colour) {
				mixes.add(mix);
			}
		}
		list.setOptions(mixes);
	}
}
