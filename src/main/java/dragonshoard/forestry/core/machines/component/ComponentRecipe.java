package dragonshoard.forestry.core.machines.component;

import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineComponent;

public abstract class ComponentRecipe extends MachineComponent implements IComponentRecipe {
	public ComponentRecipe(final Machine machine) {
		super(machine);
	}
}
