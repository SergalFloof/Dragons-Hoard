package dragonshoard.arboretum.factory.machines.brewery.window;

import dragonshoard.arboretum.core.machines.ManagerMachine;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.factory.recipes.BreweryRecipeManager;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.ItemStack;

public class SlotValidatorBreweryYeast extends SlotValidator {
	public SlotValidatorBreweryYeast() {
		super(ManagerMachine.getSpriteBlock());
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		return BreweryRecipeManager.isValidYeast(itemStack);
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal(WindowBrewery.LANG_KEY + ".tooltips.slot.yeast");
	}
}
