package dragonshoard.arboretum.api.apiculture;

import java.util.Map;

import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public interface IAlleleBeeSpecies extends IAlleleSpecies {

	/**
	 * @return the IBeeRoot
	 */
	@Override
	IBeeRoot getRoot();

	/**
	 * @return true if this species is only active at night.
	 */
	boolean isNocturnal();

	/**
	 * @return Map of possible products with the chance for drop each bee cycle. (0 - 1]
	 */
	Map<ItemStack, Float> getProductChances();

	/**
	 * @return Map of possible specialities with the chance for drop each bee cycle. (0 - 1]
	 */
	Map<ItemStack, Float> getSpecialtyChances();

	/**
	 * Only jubilant bees produce specialities.
	 *
	 * @return true if the bee is jubilant, false otherwise.
	 */
	boolean isJubilant(IBeeGenome genome, IBeeHousing housing);

	/**
	 * Gets the model location for the specified bee type.
	 */
	ResourceLocation getModel(EnumBeeType type);

	/**
	 * Registers the models for this species.
	 */
	void registerModels(Item item, IModelManager manager);
}
