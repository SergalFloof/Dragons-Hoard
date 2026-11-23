package dragonshoard.binnie.extratrees.machines.brewery.window;

import dragonshoard.binnie.extratrees.machines.brewery.recipes.BreweryRecipeManager;
import dragonshoard.forestry.core.machines.inventory.TankValidator;
import dragonshoard.forestry.core.utils.Translator;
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
