package dragonshoard.binnie.extrabees.machines.hatchery;

import dragonshoard.binnie.extrabees.gui.ExtraBeesGUID;
import dragonshoard.binnie.extrabees.machines.ExtraBeeMachines;
import dragonshoard.binnie.extrabees.machines.hatchery.window.SlotValidatorLarvae;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;

public class AlvearyHatchery extends ExtraBeeMachines.AlvearyPackage implements IMachineInformation {
	public static final int[] SLOT_LARVAE = new int[]{0, 1, 2, 3, 4};

	public AlvearyHatchery() {
		super("hatchery");
	}

	@Override
	public void createMachine(final Machine machine) {
		new ExtraBeeMachines.ComponentExtraBeeGUI(machine, ExtraBeesGUID.ALVEARY_HATCHERY);
		final ComponentInventorySlots inventory = new ComponentInventorySlots(machine);
		for (final InventorySlot slot : inventory.addSlotArray(AlvearyHatchery.SLOT_LARVAE, "hatchery")) {
			slot.setValidator(new SlotValidatorLarvae());
		}
		new ComponentFrameModifier(machine);
	}

}
