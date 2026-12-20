package dragonshoard.arboretum.core.gui.controls.listbox;

import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.core.client.gui.TextJustification;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlGenesisOption extends ControlOption<Gene> {
	public ControlGenesisOption(ControlList<Gene> parent, Gene gene, int y) {
		super(parent, gene, y);
	}

	String getAlleleName() {
		return getValue().getAlleleName();
	}

	String getChromosomeName() {
		return getValue().getShortChromosomeName();
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void onRenderBackground(int guiWidth, int guiHeight) {
		super.onRenderBackground(guiWidth, guiHeight);
		RenderUtil.drawText(new Area(0, 0, 70, 22), TextJustification.MIDDLE_CENTER, getChromosomeName(), getColor());
		RenderUtil.drawText(new Area(75, 0, 80, 22), TextJustification.MIDDLE_CENTER, getAlleleName(), getColor());
		RenderUtil.drawSolidRect(new Area(70, 2, 1, 16), -16777216 + getColor());
	}
}
