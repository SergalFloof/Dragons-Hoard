package dragonshoard.binnie.genetics.api;

import dragonshoard.binnie.core.api.genetics.IGene;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public interface IItemSerum extends IItemChargeable {
	IGene[] getGenes(ItemStack stack);

	@Nullable
	IGene getGene(ItemStack stack, int chromosome);

	ItemStack addGene(ItemStack stack, IGene gene);
}
