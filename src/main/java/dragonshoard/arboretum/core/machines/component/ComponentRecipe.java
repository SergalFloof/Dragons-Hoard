package dragonshoard.arboretum.core.machines.component;

import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachineComponent;

public abstract class ComponentRecipe extends MachineComponent implements IComponentRecipe {
	public ComponentRecipe(final Machine machine) {
		super(machine);
	}
}
