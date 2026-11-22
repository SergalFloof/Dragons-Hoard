package dragonshoard.binnie.extrabees.machines.stimulator;


import dragonshoard.binnie.extrabees.gui.ExtraBeesGUID;
import dragonshoard.binnie.extrabees.machines.ExtraBeeMachines;
import dragonshoard.binnie.extrabees.machines.stimulator.window.SlotValidatorCircuit;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.power.ComponentPowerReceptor;

public class AlvearyStimulator extends ExtraBeeMachines.AlvearyPackage implements IMachineInformation {
	public static final int SLOT_CIRCUIT = 0;

	public AlvearyStimulator() {
		super("stimulator");
	}

	@Override
	public void createMachine(final Machine machine) {
		new ExtraBeeMachines.ComponentExtraBeeGUI(machine, ExtraBeesGUID.ALVEARY_STIMULATOR);
		final ComponentInventorySlots inventory = new ComponentInventorySlots(machine);
		inventory.addSlot(AlvearyStimulator.SLOT_CIRCUIT, getSlotRL("circuit")).setValidator(new SlotValidatorCircuit());
		final ComponentPowerReceptor power = new ComponentPowerReceptor(machine);
		new ComponentStimulatorModifier(machine);
	}
}
