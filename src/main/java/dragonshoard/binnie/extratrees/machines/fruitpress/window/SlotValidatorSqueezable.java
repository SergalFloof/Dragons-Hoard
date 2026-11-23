package dragonshoard.binnie.extratrees.machines.fruitpress.window;

import dragonshoard.binnie.extratrees.machines.fruitpress.recipes.FruitPressRecipeManager;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.world.item.ItemStack;

public class SlotValidatorSqueezable extends SlotValidator {
	public SlotValidatorSqueezable() {
		super(ManagerMachine.getSpriteBlock());
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		return FruitPressRecipeManager.isInput(itemStack);
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("extratrees.machine.press.tooltips.fruit");
	}
}
