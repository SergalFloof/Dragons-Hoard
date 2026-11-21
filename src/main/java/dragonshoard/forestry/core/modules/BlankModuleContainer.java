package dragonshoard.forestry.core.modules;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.AbstractMod;

public abstract class BlankModuleContainer extends AbstractMod {

    protected final ModuleContainer container;

    public BlankModuleContainer() {
        super();
        this.container = new ModuleContainer(getModId(), this::isAvailable);
        ForestryAPI.moduleManager.registerContainers(container);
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