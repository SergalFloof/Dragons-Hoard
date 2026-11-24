package dragonshoard.forestry.core.modules;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.modules.IForestryModule;
import dragonshoard.forestry.api.modules.IModuleContainer;
import dragonshoard.forestry.modules.ForestryPluginUtil;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.File;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ModuleContainer implements IModuleContainer {

    private static final String CONFIG_CATEGORY = "modules";

    protected final Set<IForestryModule> loadedModules;
    protected final Set<IForestryModule> unloadedModules;

    protected final File configFolder;
    protected final ForgeConfigSpec configModules;

    protected final String containerID;
    protected final ContainerState state;

    protected final Set<IConfigHandler> configHandlers;

    private final Map<String, ForgeConfigSpec.BooleanValue> moduleOptions;

    public ModuleContainer(String containerID, ContainerState state) {
        this.containerID = containerID;
        this.state = state;

        this.loadedModules = new LinkedHashSet<>();
        this.unloadedModules = new LinkedHashSet<>();
        this.configHandlers = new HashSet<>();
        this.moduleOptions = new HashMap<>();

        this.configFolder = FMLPaths.CONFIGDIR.get()
                .resolve(Constants.FORESTRY_CONFIG_FOLDER)
                .resolve(containerID)
                .toFile();

        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("Enable or disable individual modules.")
                .push(CONFIG_CATEGORY);

        List<IForestryModule> modules =
                ForestryPluginUtil.getForestryModules()
                        .getOrDefault(containerID, List.of());

        for (IForestryModule module : modules) {
            ForestryModule info =
                    module.getClass().getAnnotation(ForestryModule.class);

            if (info == null) {
                continue;
            }

            String comment = ForestryPluginUtil.getComment(module);

            ForgeConfigSpec.BooleanValue option =
                    builder.comment(comment)
                            .define(info.moduleID(), true);

            moduleOptions.put(info.moduleID(), option);
        }

        builder.pop();

        this.configModules = builder.build();

        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                configModules,
                Constants.FORESTRY_CONFIG_FOLDER
                        + containerID
                        + "/modules.toml"
        );
    }

    public void setupAPI() {
        for (IForestryModule module : loadedModules) {
            module.setupAPI();
        }

        for (IForestryModule module : unloadedModules) {
            module.disabledSetupAPI();
        }
    }

    protected void runPreInit() {
        for (IConfigHandler handler : configHandlers) {
            handler.loadConfig();
        }

        for (IForestryModule module : loadedModules) {
            module.registerItemsAndBlocks();
        }

        for (IForestryModule module : loadedModules) {
            module.preInit();
        }
    }

    public void runInit() {
        for (IForestryModule module : loadedModules) {
            module.doInit();
            module.registerRecipes();
        }
    }

    public void runPostInit() {
        for (IForestryModule module : loadedModules) {
            module.postInit();
        }
    }

    public void onConfigReload() {
        for (IConfigHandler handler : configHandlers) {
            handler.loadConfig();
        }
    }

    @Override
    public boolean isModuleEnabled(IForestryModule module) {
        ForestryModule info =
                module.getClass().getAnnotation(ForestryModule.class);

        if (info == null) {
            return false;
        }

        ForgeConfigSpec.BooleanValue option =
                moduleOptions.get(info.moduleID());

        return option == null
                || (configModules.isLoaded()
                        ? option.get()
                        : option.getDefault());
    }

    @Override
    public void onConfiguredModules(
            Collection<IForestryModule> activeModules,
            Collection<IForestryModule> unloadedModules
    ) {
        this.loadedModules.addAll(activeModules);
        this.unloadedModules.addAll(unloadedModules);
    }

    @Override
    public String getID() {
        return containerID;
    }

    public File getConfigFolder() {
        return configFolder;
    }

    @Override
    public ForgeConfigSpec getModulesConfig() {
        return configModules;
    }

    public void registerConfigHandler(IConfigHandler handler) {
        configHandlers.add(handler);
    }

    @Override
    public boolean isAvailable() {
        return state.isAvailable();
    }

    public interface ContainerState {
        boolean isAvailable();
    }
}