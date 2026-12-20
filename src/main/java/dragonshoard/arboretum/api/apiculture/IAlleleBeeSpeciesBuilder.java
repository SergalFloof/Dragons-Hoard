package dragonshoard.arboretum.api.apiculture;

import dragonshoard.arboretum.api.genetics.IAlleleSpeciesBuilder;
import net.minecraft.world.item.ItemStack;

public interface IAlleleBeeSpeciesBuilder extends IAlleleSpeciesBuilder {

	@Override
	IAlleleBeeSpecies build();

	/**
	 * Add a product for this bee species.
	 * Chance is between 0 and 1.
	 */
	IAlleleBeeSpeciesBuilder addProduct(ItemStack product, Float chance);

	/**
	 * Add a specialty product for this bee species.
	 * Bees only produce their specialty when they are Jubilant (see IJubilanceProvider)
	 * Chance is between 0 and 1.
	 */
	IAlleleBeeSpeciesBuilder addSpecialty(ItemStack specialty, Float chance);

	/**
	 * Set the Jubilance Provider for this bee species.
	 * Bees only produce their specialty when they are Jubilant (see IJubilanceProvider)
	 */
	IAlleleBeeSpeciesBuilder setJubilanceProvider(IJubilanceProvider provider);

	/**
	 * Make this species only active at night.
	 */
	IAlleleBeeSpeciesBuilder setNocturnal();

	/**
	 * Use this if you have custom icons for bees.
	 */
	IAlleleBeeSpeciesBuilder setCustomBeeModelProvider(IBeeModelProvider beeIconProvider);

	/**
	 * Use this if you have custom icon colours for bees (other than the default static primary + secondary colours).
	 */
	IAlleleBeeSpeciesBuilder setCustomBeeSpriteColourProvider(IBeeSpriteColourProvider beeIconColourProvider);
}
