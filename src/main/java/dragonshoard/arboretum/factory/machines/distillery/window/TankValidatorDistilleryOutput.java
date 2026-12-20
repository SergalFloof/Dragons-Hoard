package dragonshoard.arboretum.factory.machines.distillery.window;

import dragonshoard.arboretum.core.machines.inventory.TankValidator;
import dragonshoard.arboretum.factory.recipes.DistilleryRecipeManager;
import dragonshoard.core.util.Translator;
import net.minecraftforge.fluids.FluidStack;

public class TankValidatorDistilleryOutput extends TankValidator {
	@Override
	public boolean isValid(final FluidStack itemStack) {
		return DistilleryRecipeManager.isValidOutputLiquid(itemStack);
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("dragonshoard.arboretum.machine.distillery.tooltips.tank.distilled");
	}
}
