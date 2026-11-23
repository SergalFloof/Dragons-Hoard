package dragonshoard.binnie.extrabees.machines.frame.window;

import dragonshoard.forestry.api.apiculture.IHiveFrame;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import net.minecraft.world.item.ItemStack;

public class SlotValidatorFrame extends SlotValidator {
	public SlotValidatorFrame() {
		super(ManagerMachine.getSpriteFrame());
	}

	@Override
	public boolean isValid(ItemStack itemStack) {
		return !itemStack.isEmpty() && itemStack.getItem() instanceof IHiveFrame;
	}

	@Override
	public String getTooltip() {
		return "Hive Frames";
	}
}
