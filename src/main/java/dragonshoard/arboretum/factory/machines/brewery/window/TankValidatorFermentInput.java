package dragonshoard.arboretum.factory.machines.brewery.window;

import dragonshoard.arboretum.core.machines.inventory.TankValidator;
import dragonshoard.arboretum.factory.recipes.BreweryRecipeManager;
import dragonshoard.core.util.Translator;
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
