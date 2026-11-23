package dragonshoard.binnie.extratrees.machines.brewery.window;

import dragonshoard.binnie.extratrees.machines.brewery.recipes.BreweryRecipeManager;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.world.item.ItemStack;

public class SlotValidatorBreweryIngredient extends SlotValidator {
	public SlotValidatorBreweryIngredient() {
		super(ManagerMachine.getSpriteBlock());
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		return BreweryRecipeManager.isValidIngredient(itemStack);
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal(WindowBrewery.LANG_KEY + ".tooltips.slot.ingredient");
	}
}
