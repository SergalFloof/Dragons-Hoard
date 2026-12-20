package dragonshoard.arboretum.api.modules;

import java.util.Collections;
import java.util.Set;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;

/**
 * Defines a Forestry module.
 * Any class implementing this interface and annotated by {@link ForestryModule}
 * can be loaded by Forestry's module manager.
 */
public interface IForestryModule {
	default boolean isAvailable() {
		return true;
	}

	default boolean canBeDisabled() {
		return true;
	}

	default String getFailMessage() {
		return "";
	}

	/**
	 * The identifiers of the modules this module depends on.
	 */
	default Set<ResourceLocation> getDependencyUids() {
		return Collections.emptySet();
	}

	/**
	 * Called to set up the API when this module is active.
	 */
	default void setupAPI() {
	}

	/**
	 * Called to set up the API when this module is disabled
	 * or has missing dependencies.
	 */
	default void disabledSetupAPI() {
	}

	/**
	 * Registers items and blocks before preInit().
	 */
	default void registerItemsAndBlocks() {
	}

	default void preInit() {
	}

	default void registerTriggers() {
	}

	default void doInit() {
	}

	default void registerRecipes() {
	}

	default void addLootPoolNames(Set<String> lootPoolNames) {
	}

	default void postInit() {
	}

	/**
	 * Register this module's commands.
	 */
	default void registerCommands(
			CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
