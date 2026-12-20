package dragonshoard.arboretum.genetics.machine.polymeriser;

import dragonshoard.arboretum.api.genetics.IItemChargeable;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.genetics.modules.ModuleMachine;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.ItemStack;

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
