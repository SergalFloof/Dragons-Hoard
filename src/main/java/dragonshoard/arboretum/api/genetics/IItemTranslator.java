package dragonshoard.arboretum.api.genetics;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;

/**
 * Translates items into genetic data. Used by the treealyzer and the farm to convert foreign saplings.
 */
public interface IItemTranslator<I extends IIndividual> extends IIndividualTranslator<I, ItemStack> {

	@Nullable
	@Override
	I getIndividualFromObject(ItemStack itemStack);
}
