package dragonshoard.forestry.genetics.machine.acclimatiser;

import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.genetics.api.acclimatiser.IToleranceType;
import net.minecraft.item.ItemStack;

public class ValidatorAcclimatiserItem extends SlotValidator {
	public ValidatorAcclimatiserItem() {
		super(null);
	}

	@Override
	public boolean isValid(final ItemStack stack) {
		for (final IToleranceType type : Acclimatiser.getToleranceTypes()) {
			if (type.hasEffect(stack)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("genetics.machine.lab_machine.acclimatiser.tooltips.slots.acclimatising");
	}
}
