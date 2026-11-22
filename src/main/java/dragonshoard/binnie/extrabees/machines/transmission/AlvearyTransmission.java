package dragonshoard.binnie.extrabees.machines.transmission;


import dragonshoard.binnie.extrabees.machines.ExtraBeeMachines;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;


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
