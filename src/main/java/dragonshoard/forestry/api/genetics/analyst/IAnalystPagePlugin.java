package dragonshoard.forestry.api.genetics.analyst;


import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IIndividual;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public interface IAnalystPagePlugin<T extends IIndividual> {
	boolean handles(IIndividual individual);

	@SideOnly(Side.CLIENT)
	void addAnalystPages(T individual, IWidget parent, IArea pageSize, List<ITitledWidget> analystPages, IAnalystManager analystManager);
}
