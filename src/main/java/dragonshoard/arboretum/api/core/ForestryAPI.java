package dragonshoard.arboretum.api.core;

import java.util.Set;

import dragonshoard.arboretum.api.climate.IClimateManager;
import dragonshoard.arboretum.api.farming.IFarmRegistry;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.farming.ISimpleFarmLogic;
import dragonshoard.arboretum.api.modules.IModuleContainer;
import dragonshoard.arboretum.api.modules.IModuleManager;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Forestry's API is divided into several subcategories to make it easier to understand.
 * <p>
 * If you need to distribute API files, try to only include the parts you are actually
 * using to minimize conflicts due to API changes.
 * <p>
 * .core     - Miscellaneous base classes and interfaces as well as some basics for tools, armor, game modes and stuff needed by biome mods.
 * .fuels    - Managers and classes to facilitate adding fuels to various engines and machines.
 * .recipes  - Managers and helpers to facilitate adding new recipes to various machines.
 * .storage  - Managers, events and interfaces for defining new backpacks and handling backpack behaviour.
 * .genetics - Shared code for all genetic subclasses.
 * \ .apiculture       - Bees.
 * \ .arboriculture    - Trees.
 * \ .lepidopterology  - Butterflies.
 * <p>
 * Note that if Forestry is not present, all these references will be null.
 */
public class ForestryAPI {

	/**
	 * The main mod instance for dragonshoard.arboretum.
	 */
	public static Object instance;

	/**
	 * A {@link ITextureManager} needed for some things in the API.
	 */
	@OnlyIn(Dist.CLIENT)
	public static ITextureManager textureManager;

	@OnlyIn(Dist.CLIENT)
	public static IModelManager modelManager;

	/**
	 * @deprecated Please use {@link dragonshoard.arboretum.api.climate.ClimateManager#climateRoot}.
	 */
	@Deprecated
	public static IClimateManager climateManager;

	/**
	 * Instance of the module manager of dragonshoard.arboretum.
	 * This can be used to register {@link IModuleContainer}s in the constructor of your mod.
	 */
	public static IModuleManager moduleManager;

	/**
	 * A registry for register fertilizers, {@link IFarmable}s and {@link ISimpleFarmLogic}s
	 */
	public static IFarmRegistry farmRegistry;

	/**
	 * The currently active {@link IGameMode}.
	 */
	public static IGameMode activeMode;

	/**
	 * Provides information on certain Forestry constants (Villager IDs, Chest gen keys, etc)
	 */
	public static IForestryConstants forestryConstants;

	/**
	 * The currently enabled Forestry modules.
	 * Can be used to check if certain features are available, for example:
	 * ForestryAPI.enabledModules.contains(new ResourceLocation("arboretum", "apiculture"))
	 */
	public static Set<ResourceLocation> enabledModules;

	/**
	 * The currently enabled Forestry modules.
	 * Can be used to check if certain features are available, for example:
	 * ForestryAPI.enabledPlugins.contains("dragonshoard.arboretum.apiculture")
	 *
	 * @deprecated Use {@link #enabledModules}
	 */
	@Deprecated
	public static Set<String> enabledPlugins;

	/**
	 * Instance of the errorStateRegistry for registering errors.
	 * Also creates new instances of IErrorLogic.
	 */
	public static IErrorStateRegistry errorStateRegistry;
}
