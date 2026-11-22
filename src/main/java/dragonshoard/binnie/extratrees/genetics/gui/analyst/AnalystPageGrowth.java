package dragonshoard.binnie.extratrees.genetics.gui.analyst;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.api.genetics.IBreedingSystem;
import dragonshoard.binnie.core.api.gui.IArea;
import dragonshoard.binnie.core.api.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.binnie.core.util.TimeUtil;
import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.genetics.api.analyst.AnalystConstants;
import net.minecraft.util.text.TextFormatting;

public class AnalystPageGrowth extends Control implements ITitledWidget {
	public AnalystPageGrowth(IWidget parent, IArea area, IIndividual ind) {
		super(parent, area);
		setColor(3355443);
		int y = 4;
		IAlleleSpecies species = ind.getGenome().getPrimary();
		new ControlTextCentered(this, y, TextFormatting.UNDERLINE + getTitle()).setColor(getColor());
		y += 12;
		if (ind instanceof ITree) {
			ITree tree = (ITree) ind;
			int mat = tree.getGenome().getMaturationTime();
			new ControlTextCentered(this, y, Translator.translateToLocal(AnalystConstants.GROWTH_KEY + ".mature")).setColor(getColor());
			y += 12;
			new ControlTextCentered(this, y, TextFormatting.BOLD + TimeUtil.getTimeString(Math.round(1373.3999f * mat))).setColor(getColor());
			y += 22;
			IBreedingSystem treeSystem = dragonshoard.binnie.GENETICS.getSystem(TreeManager.treeRoot);
			new ControlTextCentered(this, y, TextFormatting.ITALIC + Translator.translateToLocal(AnalystConstants.GROWTH_KEY + ".height") + ": " + treeSystem.getAlleleName(EnumTreeChromosome.HEIGHT, ind.getGenome().getActiveAllele(EnumTreeChromosome.HEIGHT))).setColor(getColor());
			y += 12;
			new ControlTextCentered(this, y, TextFormatting.ITALIC + Translator.translateToLocal(AnalystConstants.GROWTH_KEY + ".girth") + ": " + treeSystem.getAlleleName(EnumTreeChromosome.GIRTH, ind.getGenome().getActiveAllele(EnumTreeChromosome.GIRTH))).setColor(getColor());
		}
	}

	@Override
	public String getTitle() {
		return Translator.translateToLocal(AnalystConstants.GROWTH_KEY + ".title");
	}
}
