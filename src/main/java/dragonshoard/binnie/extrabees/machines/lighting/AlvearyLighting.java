package dragonshoard.binnie.extrabees.machines.lighting;

import dragonshoard.binnie.core.gui.minecraft.IMachineInformation;
import dragonshoard.binnie.core.machines.Machine;
import dragonshoard.binnie.extrabees.machines.ExtraBeeMachines;

public class AlvearyLighting extends ExtraBeeMachines.AlvearyPackage implements IMachineInformation {
	public AlvearyLighting() {
		super("lighting");
	}

	@Override
	public void createMachine(final Machine machine) {
		new ComponentLighting(machine);
	}
}

