package dragonshoard.arboretum.api.genetics;

import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.ISpeciesRoot;

public interface IItemChargeable {
	int getCharges(ItemStack stack);

	int getMaxCharges(ItemStack stack);

	@Nullable
	ISpeciesRoot getSpeciesRoot(ItemStack stack);
}
