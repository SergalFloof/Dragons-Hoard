
package forestry.modules;

import com.google.common.collect.ImmutableSet;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;

import net.minecraft.resources.ResourceLocation;

import forestry.api.modules.ForestryModule;
import forestry.api.modules.IForestryModule;
import forestry.core.IPickupHandler;
import forestry.core.IResupplyHandler;
import forestry.core.ISaveEventHandler;
import forestry.core.config.Constants;
import forestry.core.network.IPacketRegistry;

public class BlankForestryModule implements IForestryModule {

	/**
	 * The module IDs of any other modules this module depends on.
	 */
	@Override
	public Set<ResourceLocation> getDependencyUids() {
		return ImmutableSet.of(
				new ResourceLocation(
						Constants.MOD_ID,
						ForestryModuleUids.CORE));
	}

	@Override
	public String toString() {
		ForestryModule forestryModule =
				getClass().getAnnotation(ForestryModule.class);

		if (forestryModule == null) {
			return getClass().getSimpleName();
		}

		return forestryModule.name() + " Module";
	}

	@Nullable
	public ISaveEventHandler getSaveEventHandler() {
		return null;
	}

	@Nullable
	public IPacketRegistry getPacketRegistry() {
		return null;
	}

	@Nullable
	public IPickupHandler getPickupHandler() {
		return null;
	}

	@Nullable
	public IResupplyHandler getResupplyHandler() {
		return null;
	}
	/**
	 * Registers items to the backpack system.
	 */
	public void registerBackpackItems() {
	}

	/**
	 * Registers crates.
	 */
	public void registerCrates() {
	}
}
