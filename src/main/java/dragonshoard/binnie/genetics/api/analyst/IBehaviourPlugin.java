package dragonshoard.binnie.genetics.api.analyst;

import dragonshoard.binnie.core.api.gui.IWidget;
import dragonshoard.forestry.api.genetics.IIndividual;

public interface IBehaviourPlugin<T extends IIndividual> {
	int addBehaviourPages(T individual, IWidget parent, int y);
}
