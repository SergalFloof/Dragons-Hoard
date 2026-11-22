package dragonshoard.forestry.genetics.machine.analyser;

import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import net.minecraft.item.ItemStack;

public class SlotValidatorUnanalysed extends SlotValidator {
	public SlotValidatorUnanalysed() {
		super(null);
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		return ManagerGenetics.isAnalysable(itemStack) && !ManagerGenetics.isAnalysed(itemStack);
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("genetics.machine.lab_machine.analyser.tooltips.slots.unanalysed");
	}
}
