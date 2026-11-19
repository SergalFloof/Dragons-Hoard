package dragonshoard.binnie.core.machines.component;

import dragonshoard.binnie.core.machines.Machine;
import dragonshoard.binnie.core.machines.MachineComponent;

public abstract class ComponentRecipe extends MachineComponent implements IComponentRecipe {
	public ComponentRecipe(final Machine machine) {
		super(machine);
	}
}
