package dragonshoard.arboretum.api.botany;

import dragonshoard.arboretum.api.botany.gardening.IGardeningManager;
import dragonshoard.arboretum.api.botany.genetics.IFlowerFactory;
import dragonshoard.arboretum.api.botany.genetics.IFlowerRoot;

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
