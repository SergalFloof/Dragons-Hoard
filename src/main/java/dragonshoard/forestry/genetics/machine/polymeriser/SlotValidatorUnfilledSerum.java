package dragonshoard.forestry.genetics.machine.polymeriser;

import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.genetics.api.IItemChargeable;
import dragonshoard.forestry.genetics.modules.ModuleMachine;
import net.minecraft.item.ItemStack;

public class SlotValidatorUnfilledSerum extends SlotValidator {
	public SlotValidatorUnfilledSerum() {
		super(ModuleMachine.getSpriteSerum());
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		return itemStack.getItem() instanceof IItemChargeable;
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("genetics.machine.polymeriser.tooltips.slots.unfilled");
	}
}
