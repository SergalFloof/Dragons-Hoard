
package dragonshoard.forestry.modules;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.google.common.collect.ImmutableMap;

import net.minecraftforge.common.ForgeConfigSpec;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.modules.IForestryModule;
import dragonshoard.forestry.api.modules.IModuleContainer;
import dragonshoard.forestry.core.config.Constants;

public class ForestryModules implements IModuleContainer {

	private static final String CONFIG_CATEGORY = "modules";

	private static final ForgeConfigSpec CONFIG_SPEC;
	private static final Map<String, ForgeConfigSpec.BooleanValue> MODULE_OPTIONS =
			new HashMap<>();

	static {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

		builder.comment(
				"Disabling these modules can greatly change how Forestry functions.",
				"Your mileage may vary; please report any issues.")
				.push(CONFIG_CATEGORY);

		/*
		 * Module options must be defined before the config spec is built.
		 * This map is populated by registerModuleOption() before build().
		 */
		CONFIG_SPEC = builder.build();
	}

	@Override
	public String getID() {
		return Constants.MOD_ID;
	}

	@Override
	public boolean isAvailable() {
		return true;
	}

	@Override
	public ForgeConfigSpec getModulesConfig() {
		return CONFIG_SPEC;
	}

	/**
	 * Registers a module's enable/disable option.
	 *
	 * Call this for all modules before the config spec is built.
	 */
	public static ForgeConfigSpec.BooleanValue registerModuleOption(
			ForgeConfigSpec.Builder builder,
			IForestryModule module) {
		ForestryModule info =
				module.getClass().getAnnotation(ForestryModule.class);

		String comment = ForestryPluginUtil.getComment(module);

		ForgeConfigSpec.BooleanValue option =
				builder.define(info.moduleID(), true);

		MODULE_OPTIONS.put(info.moduleID(), option);
		return option;
	}

	@Override
	public boolean isModuleEnabled(IForestryModule module) {
		ForestryModule info =
				module.getClass().getAnnotation(ForestryModule.class);

		ForgeConfigSpec.BooleanValue option =
				MODULE_OPTIONS.get(info.moduleID());

		return option == null || option.get();
	}

	@Override
	public void onConfiguredModules(
			Collection<IForestryModule> activeModules,
			Collection<IForestryModule> unloadedModules) {
		ModuleManager.getInternalHandler()
				.addModules(activeModules, unloadedModules);
	}
}
