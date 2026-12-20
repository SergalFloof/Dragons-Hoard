package dragonshoard.arboretum.api.recipes;

import dragonshoard.arboretum.api.arboriculture.recipes.IBreweryManager;
import dragonshoard.arboretum.api.arboriculture.recipes.IDistilleryManager;
import dragonshoard.arboretum.api.arboriculture.recipes.IFruitPressManager;
import dragonshoard.arboretum.api.arboriculture.recipes.ILumbermillManager;

/**
 * Contains all available recipe managers for Forestry machines and items.
 */
public class RecipeManagers {

	/**
	 * Allows you to add recipes to the carpenter. See {@link ICarpenterManager} for details.
	 */
	public static ICarpenterManager carpenterManager;
	/**
	 * Allows you to add recipes to the centrifuge. See {@link ICentrifugeManager} for details.
	 */
	public static ICentrifugeManager centrifugeManager;
	/**
	 * Allows you to add recipes to the fermenter. See {@link IFermenterManager} for details.
	 */
	public static IFermenterManager fermenterManager;
	/**
	 * Allows you to add recipes to the moistener. See {@link IMoistenerManager} for details.
	 */
	public static IMoistenerManager moistenerManager;
	/**
	 * Allows you to add recipes to the squeezer. See {@link ISqueezerManager} for details.
	 */
	public static ISqueezerManager squeezerManager;
	/**
	 * Allows you to add recipes to the still. See {@link IStillManager} for details.
	 */
	public static IStillManager stillManager;
	/**
	 * Allows you to add recipes to the fabricator. See {@link IFabricatorManager} for details.
	 */
	public static IFabricatorManager fabricatorManager;
	/**
	 * Allows you to add smelting recipes to the fabricator. See {@link IFabricatorSmeltingManager} for details.
	 */
	public static IFabricatorSmeltingManager fabricatorSmeltingManager;
	/**
	 * Allows you to add recipes to the hygroregulator and habitatformer. See {@link IHygroregulatorManager} for details.
	 */
	public static IHygroregulatorManager hygroregulatorManager;
	
    /**
     * Allows you to add recipes to the brewery.
     */
    public static IBreweryManager breweryManager;

    /**
     * Allows you to add recipes to the distillery.
     */
    public static IDistilleryManager distilleryManager;

    /**
     * Allows you to add recipes to the fruit press.
     */
    public static IFruitPressManager fruitPressManager;

    /**
     * Allows you to add recipes to the lumbermill.
     */
    public static ILumbermillManager lumbermillManager;
}
