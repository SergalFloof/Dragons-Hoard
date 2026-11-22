package dragonshoard.binnie.core.gui;

import dragonshoard.forestry.core.gui.controls.listbox.ControlList;
import dragonshoard.forestry.core.gui.controls.listbox.ControlOption;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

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
	@SideOnly(Side.CLIENT)
	public void onRenderBackground(int guiWidth, int guiHeight) {
		super.onRenderBackground(guiWidth, guiHeight);
		RenderUtil.drawText(new Area(0, 0, 70, 22), TextJustification.MIDDLE_CENTER, getChromosomeName(), getColor());
		RenderUtil.drawText(new Area(75, 0, 80, 22), TextJustification.MIDDLE_CENTER, getAlleleName(), getColor());
		RenderUtil.drawSolidRect(new Area(70, 2, 1, 16), -16777216 + getColor());
	}
}
