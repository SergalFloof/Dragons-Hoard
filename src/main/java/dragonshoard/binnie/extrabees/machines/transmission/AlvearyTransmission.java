package dragonshoard.binnie.extrabees.machines.transmission;


import dragonshoard.binnie.core.gui.minecraft.IMachineInformation;
import dragonshoard.binnie.core.machines.power.ComponentPowerReceptor;
import dragonshoard.binnie.extrabees.machines.ExtraBeeMachines;
import dragonshoard.forestry.core.machines.Machine;


public class AlvearyTransmission extends ExtraBeeMachines.AlvearyPackage implements IMachineInformation {
	public AlvearyTransmission() {
		super("transmission");
	}

	@Override
	public void createMachine(final Machine machine) {
		new ComponentPowerReceptor(machine, 1000);
		new ComponentTransmission(machine);
	}

}
