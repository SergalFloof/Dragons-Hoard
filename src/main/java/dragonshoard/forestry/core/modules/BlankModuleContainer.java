package dragonshoard.forestry.core.modules;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.AbstractMod;
import dragonshoard.forestry.modules.ModuleManager;

public abstract class BlankModuleContainer extends AbstractMod {

    protected final ModuleContainer container;

    public BlankModuleContainer() {
        super();

        this.container = new ModuleContainer(getModId(), this::isAvailable);

        // Initialize the shared manager even if Forestry's mod
        // constructor has not run yet.
        ModuleManager moduleManager = ModuleManager.getInstance();
        ForestryAPI.moduleManager = moduleManager;
        moduleManager.registerContainers(container);
    }

    

    @Override
    public void init() {
        super.init();
        container.runInit();
    }

    @Override
    public void postInit() {
        super.postInit();
        container.runPostInit();
    }
}