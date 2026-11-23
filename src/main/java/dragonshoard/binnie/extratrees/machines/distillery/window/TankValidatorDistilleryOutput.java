package dragonshoard.binnie.extratrees.machines.distillery.window;

import dragonshoard.binnie.extratrees.machines.distillery.recipes.DistilleryRecipeManager;
import dragonshoard.forestry.core.machines.inventory.TankValidator;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraftforge.fluids.FluidStack;

public class TankValidatorDistilleryOutput extends TankValidator {
	@Override
	public boolean isValid(final FluidStack itemStack) {
		return DistilleryRecipeManager.isValidOutputLiquid(itemStack);
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("extratrees.machine.distillery.tooltips.tank.distilled");
	}
}
