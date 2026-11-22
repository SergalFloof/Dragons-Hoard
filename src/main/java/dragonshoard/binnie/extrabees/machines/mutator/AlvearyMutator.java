package dragonshoard.binnie.extrabees.machines.mutator;

import dragonshoard.binnie.extrabees.gui.ExtraBeesGUID;
import dragonshoard.binnie.extrabees.machines.ExtraBeeMachines;
import dragonshoard.binnie.extrabees.machines.mutator.window.SlotValidatorMutator;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;

public class AlvearyMutator extends ExtraBeeMachines.AlvearyPackage implements IMachineInformation {
	public static final int SLOT_MUTATOR = 0;

	public AlvearyMutator() {
		super("mutator");
	}

	@Override
	public void createMachine(final Machine machine) {
		new ExtraBeeMachines.ComponentExtraBeeGUI(machine, ExtraBeesGUID.ALVEARY_MUTATOR);
		final ComponentInventorySlots inventory = new ComponentInventorySlots(machine);
		inventory.addSlot(AlvearyMutator.SLOT_MUTATOR, getSlotRL("mutator")).setValidator(new SlotValidatorMutator());
		new ComponentMutatorModifier(machine);
	}

}
