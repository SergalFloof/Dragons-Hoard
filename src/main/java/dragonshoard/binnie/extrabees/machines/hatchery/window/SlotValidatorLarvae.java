package dragonshoard.binnie.extrabees.machines.hatchery.window;

import dragonshoard.binnie.extrabees.utils.Utils;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import net.minecraft.world.item.ItemStack;

public class SlotValidatorLarvae extends SlotValidator {
	public SlotValidatorLarvae() {
		super(ManagerMachine.getSpriteBee());
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		return Utils.getBeeRoot().isMember(itemStack) && Utils.getBeeRoot().getType(itemStack) == EnumBeeType.LARVAE;
	}

	@Override
	public String getTooltip() {
		return "Larvae";
	}
}
