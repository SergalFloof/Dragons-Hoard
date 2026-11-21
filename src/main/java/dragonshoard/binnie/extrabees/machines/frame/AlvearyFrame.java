package dragonshoard.binnie.extrabees.machines.frame;

import dragonshoard.binnie.core.gui.minecraft.IMachineInformation;
import dragonshoard.binnie.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.binnie.extrabees.gui.ExtraBeesGUID;
import dragonshoard.binnie.extrabees.machines.ExtraBeeMachines;
import dragonshoard.binnie.extrabees.machines.frame.window.SlotValidatorFrame;
import dragonshoard.forestry.core.machines.Machine;

public class AlvearyFrame extends ExtraBeeMachines.AlvearyPackage implements IMachineInformation {
	public static final int SLOT_FRAME = 0;

	public AlvearyFrame() {
		super("frame");
	}

	@Override
	public void createMachine(final Machine machine) {
		new ExtraBeeMachines.ComponentExtraBeeGUI(machine, ExtraBeesGUID.ALVEARY_FRAME);
		final ComponentInventorySlots inventory = new ComponentInventorySlots(machine);
		inventory.addSlot(AlvearyFrame.SLOT_FRAME, getSlotRL("frame")).setValidator(new SlotValidatorFrame());
		new ComponentFrameModifier(machine);
	}

}
