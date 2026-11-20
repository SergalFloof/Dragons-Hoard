package dragonshoard.forestry.api.genetics;

import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public interface IItemChargeable {
	int getCharges(ItemStack stack);

	int getMaxCharges(ItemStack stack);

	@Nullable
	ISpeciesRoot getSpeciesRoot(ItemStack stack);
}
