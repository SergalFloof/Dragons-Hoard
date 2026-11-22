package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.api.genetics.IBreedingSystem;
import dragonshoard.binnie.core.api.gui.IArea;
import dragonshoard.binnie.core.api.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.genetics.api.analyst.AnalystConstants;
import net.minecraft.util.text.TextFormatting;

public class AnalystPageKaryogram extends Control implements ITitledWidget {
	public AnalystPageKaryogram(IWidget parent, IArea area, IIndividual ind) {
		super(parent, area);
		setColor(10040319);
		int y = 4;
		new ControlTextCentered(this, y, TextFormatting.UNDERLINE + getTitle()).setColor(getColor());
		y += 16;
		y += 8;
		ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(ind);
		IBreedingSystem system = dragonshoard.binnie.GENETICS.getSystem(root);
		int maxBiomePerLine = (int) ((getWidth() + 4.0f - 16.0f) / 22.0f);
		int karygramX = (getWidth() - (Math.min(maxBiomePerLine, system.getActiveKaryotype().size()) * 18 - 4)) / 2;
		int dx = 0;
		int dy = 0;
		int rem = system.getActiveKaryotype().size();
		for (IChromosomeType type : system.getActiveKaryotype()) {
			new ControlAnalystChromosome(this, karygramX + dx, y + dy, root, type, ind.getGenome().getActiveAllele(type), ind.getGenome().getInactiveAllele(type));
			dx += 22;
			if (dx >= 22 * maxBiomePerLine - 22) {
				rem -= maxBiomePerLine - 1;
				if (rem < maxBiomePerLine) {
					karygramX += (maxBiomePerLine - 1 - rem) * 22 / 2.0f;
				}
				dx = 0;
				dy += 28;
			}
		}
	}

	@Override
	public String getTitle() {
		return Translator.translateToLocal(AnalystConstants.KARYOGRAM_KEY + ".title");
	}
}
