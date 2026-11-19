package dragonshoard.binnie.genetics.api.analyst;

import dragonshoard.binnie.core.api.gui.IWidget;
import dragonshoard.forestry.api.genetics.IIndividual;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface IBiologyPlugin<T extends IIndividual> {
	@SideOnly(Side.CLIENT)
	int addBiologyPages(T individual, IWidget parent, int y, IAnalystManager analystManager);
}
