package dragonshoard.forestry.factory.machines.distillery.window;

import dragonshoard.forestry.core.machines.inventory.TankValidator;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.factory.recipes.DistilleryRecipeManager;
import net.minecraftforge.fluids.FluidStack;

public class TankValidatorDistilleryInput extends TankValidator {
	@Override
	public boolean isValid(final FluidStack itemStack) {
		return DistilleryRecipeManager.isValidInputLiquid(itemStack);
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("dragonshoard.forestry.machine.distillery.tooltips.tank.distillable");
	}
}
