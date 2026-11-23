package dragonshoard.binnie.extrabees.machines.stimulator.window;

import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import net.minecraft.world.item.ItemStack;

public class SlotValidatorCircuit extends SlotValidator {
	public SlotValidatorCircuit() {
		super(ManagerMachine.getSpriteCircuit());
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		return !itemStack.isEmpty() && ChipsetManager.circuitRegistry.isChipset(itemStack);
	}

	@Override
	public String getTooltip() {
		return "Forestry Circuits";
	}
}
