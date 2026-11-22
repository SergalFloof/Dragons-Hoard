package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.binnie.core.api.gui.IArea;
import dragonshoard.binnie.core.api.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.genetics.api.analyst.AnalystConstants;
import dragonshoard.forestry.genetics.api.analyst.IBehaviourPlugin;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class AnalystPageBehaviour<T extends IIndividual> extends Control implements ITitledWidget {

	public AnalystPageBehaviour(IWidget parent, IArea area, T ind, IBehaviourPlugin<T> behaviourPlugin) {
		super(parent, area);
		setColor(0x660033);
		int y = 4;
		new ControlTextCentered(this, y, TextFormatting.UNDERLINE + getTitle()).setColor(getColor());
		y += 12;
		y = behaviourPlugin.addBehaviourPages(ind, this, y);
	}

	@Override
	public String getTitle() {
		return Translator.translateToLocal(AnalystConstants.BEHAVIOUR_KEY + "");
	}
}
