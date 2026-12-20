package dragonshoard.arboretum.core.fluids;

import net.minecraftforge.fluids.FluidStack;

// Shared fluid-consumption interface used by Forestry.
public interface IDrinkLiquid {
	boolean isConsumable();

	int getColour();

	String getName();

	float getTransparency();

	String getIdentifier();

	float getABV();

	FluidStack get(final int p0);
}
