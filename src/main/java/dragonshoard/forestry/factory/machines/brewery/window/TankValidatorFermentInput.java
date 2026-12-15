package dragonshoard.forestry.factory.machines.brewery.window;

import dragonshoard.core.util.Translator;
import dragonshoard.forestry.core.machines.inventory.TankValidator;
import dragonshoard.forestry.factory.recipes.BreweryRecipeManager;
import net.minecraftforge.fluids.FluidStack;

public class TankValidatorFermentInput extends TankValidator {
	@Override
	public boolean isValid(final FluidStack itemStack) {
		return BreweryRecipeManager.isValidInputLiquid(itemStack);
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal(WindowBrewery.LANG_KEY + ".tooltips.tank.fermentable");
	}
}
