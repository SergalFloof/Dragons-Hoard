package dragonshoard.binnie.extrabees.machines.rainshield;

import dragonshoard.binnie.extrabees.machines.ExtraBeeMachines;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;


public class AlvearyRainShield extends ExtraBeeMachines.AlvearyPackage implements IMachineInformation {
	public AlvearyRainShield() {
		super("rainshield");
	}

	@Override
	public void createMachine(final Machine machine) {
		new ComponentRainShield(machine);
	}
}
