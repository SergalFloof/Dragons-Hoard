package dragonshoard.binnie.extrabees.machines.mutator.window;

import dragonshoard.forestry.apiculture.inventory.AlvearyMutationHandler;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import net.minecraft.world.item.ItemStack;

public class SlotValidatorMutator extends SlotValidator {
	public SlotValidatorMutator() {
		super(ManagerMachine.getSpriteBee());
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		return AlvearyMutationHandler.isMutationItem(itemStack);
	}

	@Override
	public String getTooltip() {
		return "Mutagenic Agents";
	}
}
