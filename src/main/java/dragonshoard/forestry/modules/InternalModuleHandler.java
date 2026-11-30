
package dragonshoard.forestry.modules;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraftforge.api.distmarker.Dist;

import dragonshoard.forestry.api.modules.IForestryModule;
import dragonshoard.forestry.core.IPickupHandler;
import dragonshoard.forestry.core.IResupplyHandler;
import dragonshoard.forestry.core.ISaveEventHandler;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.core.utils.Log;

public class InternalModuleHandler {

    public enum Stage {
        SETUP,
        SETUP_DISABLED,
        REGISTER,
        PRE_INIT,
        BACKPACKS_CRATES,
        INIT,
        POST_INIT,
        FINISHED
    }

    protected final Set<BlankForestryModule> modules = new LinkedHashSet<>();

    protected final Set<IForestryModule> disabledModules = new LinkedHashSet<>();

    protected final ModuleManager moduleManager;

    private Stage stage = Stage.SETUP;

    public InternalModuleHandler(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    public void addModules(
            Collection<IForestryModule> activeModules,
            Collection<IForestryModule> disabledModules) {
        if (stage != Stage.SETUP) {
            throw new IllegalStateException(
                    "Tried to register modules outside of SETUP");
        }

        for (IForestryModule module : activeModules) {
            if (module instanceof BlankForestryModule forestryModule) {
                this.modules.add(forestryModule);
            }
        }

        this.disabledModules.addAll(disabledModules);
    }

    public Stage getStage() {
        return stage;
    }

    public void runSetup() {
        stage = Stage.SETUP;

        for (IForestryModule module : modules) {
            Log.debug("Setup API Start: {}", module);
            module.setupAPI();
            Log.debug("Setup API Complete: {}", module);
        }

        stage = Stage.SETUP_DISABLED;

        for (IForestryModule module : disabledModules) {
            Log.debug("Disabled-Setup Start: {}", module);
            module.disabledSetupAPI();
            Log.debug("Disabled-Setup Complete: {}", module);
        }

        stage = Stage.REGISTER;

        for (IForestryModule module : modules) {
            Log.debug("Register Items and Blocks Start: {}", module);
            module.registerItemsAndBlocks();
            Log.debug("Register Items and Blocks Complete: {}", module);
        }
    }

    public void runPreInit(Dist dist) {
        stage = Stage.PRE_INIT;

        for (BlankForestryModule module : modules) {
            Log.debug("Pre-Init Start: {}", module);

            registerHandlers(module, dist);
            module.preInit();

            Log.debug("Pre-Init Complete: {}", module);
        }
    }

    private void registerHandlers(BlankForestryModule module, Dist dist) {
        Log.debug("Registering Handlers for Module: {}", module);

        IPacketRegistry packetRegistry = module.getPacketRegistry();
        if (packetRegistry != null) {
            packetRegistry.registerPacketsServer();

            if (dist == Dist.CLIENT) {
                packetRegistry.registerPacketsClient();
            }
        }

        IPickupHandler pickupHandler = module.getPickupHandler();
        if (pickupHandler != null) {
            ModuleManager.pickupHandlers.add(pickupHandler);
        }

        ISaveEventHandler saveHandler = module.getSaveEventHandler();
        if (saveHandler != null) {
            ModuleManager.saveEventHandlers.add(saveHandler);
        }

        IResupplyHandler resupplyHandler = module.getResupplyHandler();
        if (resupplyHandler != null) {
            ModuleManager.resupplyHandlers.add(resupplyHandler);
        }
    }

    public void runInit() {
        stage = Stage.INIT;

        for (IForestryModule module : modules) {
            Log.debug("Init Start: {}", module);
            module.doInit();
            module.registerRecipes();
            Log.debug("Init Complete: {}", module);
        }
    }

    public void runPostInit() {
        stage = Stage.POST_INIT;

        for (IForestryModule module : modules) {
            Log.debug("Post-Init Start: {}", module);
            module.postInit();
            Log.debug("Post-Init Complete: {}", module);
        }

        stage = Stage.FINISHED;
    }

    public void runRegisterBackpacksAndCrates() {
        stage = Stage.BACKPACKS_CRATES;

        for (BlankForestryModule module : modules) {
            if (moduleManager.isModuleEnabled(
                    Constants.ASSETS,
                    ForestryModuleUids.BACKPACKS)) {
                Log.debug("Backpacks Start: {}", module);
                module.registerBackpackItems();
                Log.debug("Backpacks Complete: {}", module);
            }

            if (moduleManager.isModuleEnabled(
                    Constants.ASSETS,
                    ForestryModuleUids.CRATE)) {
                Log.debug("Crates Start: {}", module);
                module.registerCrates();
                Log.debug("Crates Complete: {}", module);
            }
        }
    }

    public void runBookInit() {
        for (IForestryModule module : modules) {
            Log.debug("Book Entry Registration Start: {}", module);
            // Book entry registration will be migrated separately.
            Log.debug("Book Entry Registration Complete: {}", module);
        }
    }
}
