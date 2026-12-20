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

public class PageColorMixResultant extends PageAbstract<IFlowerColor> {
	private final ControlText pageSpeciesFurtherTitle;
	private final ControlColorMixBox pageSpeciesFurtherList;

	public PageColorMixResultant(IWidget parent, DatabaseTab tab) {
		super(parent, tab);
		pageSpeciesFurtherTitle = new ControlTextCentered(this, 8, Translator.translateToLocal(DatabaseConstants.BOTANY_PAGES_KEY + ".species_further.title"));
		pageSpeciesFurtherList = new ControlColorMixBox(this, 4, 20, 136, 152, ControlColorMixBox.Type.RESULTANT);
	}

	@Override
	public void onValueChanged(IFlowerColor colour) {
		List<IColorMix> mixes = new ArrayList<>();
		for (IColorMix mix : BotanyCore.getFlowerRoot().getColorMixes(false)) {
			if (mix.getResult() == colour) {
				mixes.add(mix);
			}
		}
		pageSpeciesFurtherList.setOptions(mixes);
	}
}
