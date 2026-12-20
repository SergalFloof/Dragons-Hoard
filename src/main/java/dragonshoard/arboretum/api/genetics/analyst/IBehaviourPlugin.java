package dragonshoard.arboretum.api.genetics.analyst;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IIndividual;

public interface IBehaviourPlugin<T extends IIndividual> {
	int addBehaviourPages(T individual, IWidget parent, int y);
}
