package dragonshoard.forestry.modules;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.RegisterCommandsEvent;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.modules.IForestryModule;
import dragonshoard.forestry.api.modules.IModuleContainer;
import dragonshoard.forestry.api.modules.IModuleManager;
import dragonshoard.forestry.core.IPickupHandler;
import dragonshoard.forestry.core.IResupplyHandler;
import dragonshoard.forestry.core.ISaveEventHandler;
import dragonshoard.forestry.core.utils.Log;

public class ModuleManager implements IModuleManager {

	private static final String CONFIG_CATEGORY = "modules";

	private static final ModuleManager ourInstance = new ModuleManager();

	public static final ArrayList<IPickupHandler> pickupHandlers = Lists.newArrayList();
	public static final ArrayList<ISaveEventHandler> saveEventHandlers = Lists.newArrayList();
	public static final ArrayList<IResupplyHandler> resupplyHandlers = Lists.newArrayList();

	private static final Map<ResourceLocation, IForestryModule> sortedModules =
			new LinkedHashMap<>();
	private static final Set<IForestryModule> loadedModules = new LinkedHashSet<>();
	private static final Set<IForestryModule> unloadedModules = new LinkedHashSet<>();
	private static final Map<String, IModuleContainer> moduleContainers =
			new HashMap<>();

	public static final Set<IForestryModule> configDisabledModules =
			new HashSet<>();

	public static InternalModuleHandler internalHandler;

	private ModuleManager() {
	}

	public static ModuleManager getInstance() {
		return ourInstance;
	}

	@Override
	public boolean isModuleEnabled(ResourceLocation id) {
		return sortedModules.containsKey(id);
	}

	@Override
	public void registerContainers(IModuleContainer... containers) {
		for (IModuleContainer container : containers) {
			Preconditions.checkNotNull(container);
			moduleContainers.put(container.getID(), container);
		}
	}

	@Override
	public Collection<IModuleContainer> getContainers() {
		return moduleContainers.values();
	}

	public static Set<IForestryModule> getLoadedModules() {
		return ImmutableSet.copyOf(sortedModules.values());
	}

	@Nullable
	private static IForestryModule getModuleCore(
			List<IForestryModule> forestryModules) {
		for (IForestryModule module : forestryModules) {
			ForestryModule info =
					module.getClass().getAnnotation(ForestryModule.class);

			if (module.isAvailable() && info.coreModule()) {
				return module;
			}
		}

		return null;
	}

	private static void configureModules(
			Map<String, List<IForestryModule>> modules) {
		Locale previousLocale = Locale.getDefault();
		Locale.setDefault(Locale.ENGLISH);

		try {
			Set<ResourceLocation> toLoad = new HashSet<>();
			Set<IForestryModule> modulesToLoad = new HashSet<>();

			ImmutableList<IForestryModule> allModules =
					ImmutableList.copyOf(
							modules.values().stream()
									.flatMap(Collection::stream)
									.collect(Collectors.toList()));

			for (IModuleContainer container : moduleContainers.values()) {
				String containerID = container.getID();
				List<IForestryModule> containerModules =
						modules.get(containerID);
				
				
				

				if (containerModules == null) {
					Log.debug("No modules found for container: {}", containerID);
					continue;
				}

				IForestryModule coreModule = getModuleCore(containerModules);

				if (coreModule != null) {
					containerModules.remove(coreModule);
					containerModules.add(0, coreModule);
				} else {
					Log.debug(
							"Could not find core module for the module container: {}",
							containerID);
				}

				Iterator<IForestryModule> iterator =
						containerModules.iterator();

				while (iterator.hasNext()) {
					IForestryModule module = iterator.next();

					if (!container.isAvailable()) {
						iterator.remove();
						Log.info("Module disabled: {}", module);
						continue;
					}

					if (module.canBeDisabled()
							&& !container.isModuleEnabled(module)) {
						configDisabledModules.add(module);
						iterator.remove();
						Log.info("Module disabled: {}", module);
						continue;
					}

					if (!module.isAvailable()) {
						iterator.remove();
						Log.info(
								"Module {} failed to load: {}",
								module,
								module.getFailMessage());
						continue;
					}

					ForestryModule info =
							module.getClass().getAnnotation(ForestryModule.class);

					toLoad.add(new ResourceLocation(
							info.containerID(),
							info.moduleID()));

					modulesToLoad.add(module);
				}
			}

			// Remove modules whose dependencies are unavailable.
			Iterator<IForestryModule> iterator;
			boolean changed;

			do {
				changed = false;
				iterator = modulesToLoad.iterator();

				while (iterator.hasNext()) {
					IForestryModule module = iterator.next();
					Set<ResourceLocation> dependencies =
							module.getDependencyUids();

					if (!toLoad.containsAll(dependencies)) {
						iterator.remove();
						changed = true;

						ForestryModule info =
								module.getClass().getAnnotation(ForestryModule.class);

						toLoad.remove(new ResourceLocation(
								info.containerID(),
								info.moduleID()));

						Log.warning(
								"Module {} is missing dependencies: {}",
								info.moduleID(),
								dependencies);
					}
				}
			} while (changed);

			// Sort modules so dependencies are loaded first.
			do {
				changed = false;
				iterator = modulesToLoad.iterator();

				while (iterator.hasNext()) {
					IForestryModule module = iterator.next();

					if (sortedModules.keySet()
							.containsAll(module.getDependencyUids())) {
						iterator.remove();

						ForestryModule info =
								module.getClass().getAnnotation(ForestryModule.class);

						sortedModules.put(
								new ResourceLocation(
										info.containerID(),
										info.moduleID()),
								module);

						changed = true;
						break;
					}
				}
			} while (changed);

			loadedModules.addAll(sortedModules.values());
			unloadedModules.addAll(allModules);
			unloadedModules.removeAll(sortedModules.values());

			for (IModuleContainer container : moduleContainers.values()) {
				Collection<IForestryModule> activeForContainer =
						sortedModules.values().stream()
								.filter(module -> {
									ForestryModule info = module.getClass()
											.getAnnotation(ForestryModule.class);
									return info.containerID()
											.equals(container.getID());
								})
								.collect(Collectors.toList());

				Collection<IForestryModule> unloadedForContainer =
						unloadedModules.stream()
								.filter(module -> {
									ForestryModule info = module.getClass()
											.getAnnotation(ForestryModule.class);
									return info.containerID()
											.equals(container.getID());
								})
								.collect(Collectors.toList());

				container.onConfiguredModules(
						activeForContainer,
						unloadedForContainer);
			}
			
			// Add the modules after dependency sorting and container distribution.
			internalHandler.addModules(
			        sortedModules.values(),
			        unloadedModules
			);

			ForestryAPI.enabledModules = new HashSet<>();
			ForestryAPI.enabledPlugins = new HashSet<>();

			for (IForestryModule module : sortedModules.values()) {
				ForestryModule info =
						module.getClass().getAnnotation(ForestryModule.class);

				ForestryAPI.enabledModules.add(new ResourceLocation(
						info.containerID(),
						info.moduleID()));

				if (module instanceof BlankForestryModule) {
					ForestryAPI.enabledPlugins.add(
							info.containerID() + "." + info.moduleID());
				}
			}
		} finally {
			Locale.setDefault(previousLocale);
		}
	}

	public static void runSetup() {
		Map<String, List<IForestryModule>> forestryModules =
				ForestryPluginUtil.getForestryModules();

		internalHandler = new InternalModuleHandler(getInstance());
		configureModules(forestryModules);
	}

	public static InternalModuleHandler getInternalHandler() {
		Preconditions.checkNotNull(internalHandler);
		return internalHandler;
	}

	/**
	 * Called by the Forge RegisterCommandsEvent subscriber.
	 */
	public static void registerCommands(RegisterCommandsEvent event) {
		CommandDispatcher<CommandSourceStack> dispatcher =
				event.getDispatcher();

		for (IForestryModule module : loadedModules) {
			module.registerCommands(dispatcher);
		}
	}

	public static Set<String> getLootPoolNames() {
		Set<String> lootPoolNames = new HashSet<>();

		for (IForestryModule module : loadedModules) {
			module.addLootPoolNames(lootPoolNames);
		}

		return lootPoolNames;
	}

	public static Set<String> getLootTableFiles() {
		Set<String> lootTableNames = new HashSet<>();

		for (IForestryModule module : loadedModules) {
			ForestryModule info =
					module.getClass().getAnnotation(ForestryModule.class);

			String lootTableFolder = info.lootTable();

			if (!lootTableFolder.isEmpty()) {
				lootTableNames.add(lootTableFolder);
			}
		}

		return lootTableNames;
	}
}
