package dragonshoard.arboretum.factory.recipes;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.recipes.IStillRecipe;
import net.minecraftforge.fluids.FluidStack;

public class StillRecipe implements IStillRecipe {
	private final int timePerUnit;
	private final FluidStack input;
	private final FluidStack output;

	public StillRecipe(int timePerUnit, FluidStack input, FluidStack output) {
		Preconditions.checkNotNull(input, "Still recipes need an input. Input was null.");
		Preconditions.checkNotNull(output, "Still recipes need an output. Output was null.");

		this.timePerUnit = timePerUnit;
		this.input = input;
		this.output = output;
	}

	@Override
	public int getCyclesPerUnit() {
		return timePerUnit;
	}

	@Override
	public FluidStack getInput() {
		return input;
	}

	@Override
	public FluidStack getOutput() {
		return output;
	}
}
