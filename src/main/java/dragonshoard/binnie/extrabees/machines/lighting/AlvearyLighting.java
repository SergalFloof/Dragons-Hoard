package dragonshoard.binnie.extrabees.machines.lighting;

import dragonshoard.binnie.extrabees.machines.ExtraBeeMachines;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;

public class AlvearyLighting extends ExtraBeeMachines.AlvearyPackage implements IMachineInformation {
	public AlvearyLighting() {
		super("lighting");
	}

	@Override
	public void createMachine(final Machine machine) {
		new ComponentLighting(machine);
	}
}

