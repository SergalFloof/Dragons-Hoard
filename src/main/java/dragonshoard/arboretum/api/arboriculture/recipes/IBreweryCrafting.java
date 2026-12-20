package dragonshoard.arboretum.api.arboriculture.recipes;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

public interface IBreweryCrafting {

	@Nullable
	FluidStack getInputFluid();

	@Nullable
	ItemStack[] getInputGrains();

	ItemStack getIngredient();

	ItemStack getYeast();

	boolean hasInputGrainsEmpty();
}
