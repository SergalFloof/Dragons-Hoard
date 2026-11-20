package dragonshoard.forestry.api.botany;

import dragonshoard.forestry.api.botany.gardening.IGardeningManager;
import dragonshoard.forestry.api.botany.genetics.IFlowerFactory;
import dragonshoard.forestry.api.botany.genetics.IFlowerRoot;

public class BotanyAPI {
	/**
	 * Convenient access to AlleleManager.alleleRegistry.getSpeciesRoot("rootFlowers")
	 */
	public static IFlowerRoot flowerRoot;

	/**
	 * Used to create new flowers.
	 */
	public static IFlowerFactory flowerFactory;

	/**
	 * Used to manager soil.
	 */
	public static IGardeningManager gardening;
}
