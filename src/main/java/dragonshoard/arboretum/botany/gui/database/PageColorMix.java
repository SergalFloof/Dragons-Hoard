package dragonshoard.arboretum.botany.gui.database;


import dragonshoard.arboretum.api.botany.genetics.IColorMix;
import dragonshoard.arboretum.api.botany.genetics.IFlowerColor;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.botany.core.BotanyCore;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.database.DatabaseConstants;
import dragonshoard.arboretum.core.gui.database.DatabaseTab;
import dragonshoard.arboretum.core.gui.database.PageAbstract;
import dragonshoard.core.util.Translator;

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
