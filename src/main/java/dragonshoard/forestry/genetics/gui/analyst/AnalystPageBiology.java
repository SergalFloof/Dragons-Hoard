package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.binnie.core.api.gui.IArea;
import dragonshoard.binnie.core.api.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.genetics.api.analyst.AnalystConstants;
import dragonshoard.forestry.genetics.api.analyst.IAnalystManager;
import dragonshoard.forestry.genetics.api.analyst.IBiologyPlugin;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.genetics.IIndividual;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class AnalystPageBiology<T extends IIndividual> extends Control implements ITitledWidget {

	public AnalystPageBiology(IWidget parent, IArea area, T ind, IBiologyPlugin<T> plugin, IAnalystManager analystManager) {
		super(parent, area);
		setColor(0x006666);
		int y = 4;
		new ControlTextCentered(this, y, TextFormatting.UNDERLINE + getTitle()).setColor(getColor());
		y += 12;
		y = plugin.addBiologyPages(ind, this, y, analystManager);
		setSize(new Point(getWidth(), y));
	}

	@Override
	public String getTitle() {
		return Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + "");
	}
}
