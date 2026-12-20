package dragonshoard.arboretum.api.genetics.analyst;


import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IIndividual;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IBiologyPlugin<T extends IIndividual> {
	@OnlyIn(Dist.CLIENT)
	int addBiologyPages(T individual, IWidget parent, int y, IAnalystManager analystManager);
}
