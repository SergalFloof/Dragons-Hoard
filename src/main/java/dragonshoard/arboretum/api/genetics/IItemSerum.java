package dragonshoard.arboretum.api.genetics;


import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.genetics.IGene;

public interface IItemSerum extends IItemChargeable {
	IGene[] getGenes(ItemStack stack);

	@Nullable
	IGene getGene(ItemStack stack, int chromosome);

	ItemStack addGene(ItemStack stack, IGene gene);
}
