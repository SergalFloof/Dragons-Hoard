package dragonshoard.arboretum.api.modules;

import java.util.Collection;

import net.minecraftforge.common.ForgeConfigSpec;

public interface IModuleContainer {
	/**
	 * @return Unique identifier for the module container, no spaces!
	 */
	String getID();

	boolean isAvailable();

	ForgeConfigSpec getModulesConfig();

	/**
	 * @return true if the module is enabled in the config file of this container.
	 */
	boolean isModuleEnabled(IForestryModule module);

	/**
	 * Called after configuring the modules.
	 */
	default void onConfiguredModules(
			Collection<IForestryModule> activeModules,
			Collection<IForestryModule> unloadedModules) {
	}
}