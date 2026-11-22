package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.api.genetics.IBreedingSystem;
import dragonshoard.binnie.core.api.gui.IArea;
import dragonshoard.binnie.core.api.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.genetics.api.analyst.AnalystConstants;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class AnalystPageGenome extends Control implements ITitledWidget {
	private final boolean active;

	public AnalystPageGenome(IWidget parent, IArea area, boolean active, IIndividual ind) {
		super(parent, area);
		this.active = active;
		setColor(26265);
		int y = 4;
		int width = getWidth();
		int center = width / 2;
		new ControlTextCentered(this, y, TextFormatting.UNDERLINE + getTitle()).setColor(getColor());
		y += 16;
		ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(ind);
		IBreedingSystem system = dragonshoard.binnie.GENETICS.getSystem(root);
		Control scaled = new Scaled(this, y);
		for (IChromosomeType chromo : system.getActiveKaryotype()) {
			IAllele allele = active ? ind.getGenome().getActiveAllele(chromo) : ind.getGenome().getInactiveAllele(chromo);
			String alleleName = system.getAlleleName(chromo, allele);
			int height = CraftGUI.RENDER.textHeight(alleleName, center - 2);
			new ControlText(scaled, new Area(0, y + (height - 9) / 2, center - 2, 0), system.getChromosomeShortName(chromo) + " :", TextJustification.TOP_RIGHT).setColor(getColor());
			new ControlText(scaled, new Area(center + 2, y, center - 2, 0), alleleName, TextJustification.TOP_LEFT).setColor(getColor());
			y += 3 + height;
		}
		setSize(new Point(width, y + 8));
	}

	@Override
	public String getTitle() {
		String stateKey = AnalystConstants.GENOME_KEY;
		if (active) {
			stateKey += ".active";
		} else {
			stateKey += ".inactive";
		}
		return Translator.translateToLocal(AnalystConstants.GENOME_KEY + ".title", Translator.translateToLocal(stateKey));
	}

	private static class Scaled extends Control {
		public Scaled(AnalystPageGenome analystPageGenome, int y) {
			super(analystPageGenome, 0, y, 0, 0);
		}

		@Override
		@SideOnly(Side.CLIENT)
		public void onRenderBackground(int guiWidth, int guiHeight) {
			GlStateManager.pushMatrix();
			GlStateManager.translate(10.0f, -15.0f, 0.0f);
			GlStateManager.scale(0.9f, 0.95f, 1.0f);
		}

		@Override
		@SideOnly(Side.CLIENT)
		public void onRenderForeground(int guiWidth, int guiHeight) {
			GlStateManager.popMatrix();
		}
	}
}
