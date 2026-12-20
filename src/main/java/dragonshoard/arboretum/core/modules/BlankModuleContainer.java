package dragonshoard.arboretum.core.modules;

import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.core.proxy.IProxyCore;
import dragonshoard.arboretum.modules.ModuleManager;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

public abstract class BlankModuleContainer implements IModuleLifecycle {

    protected final ModuleContainer container;

    public BlankModuleContainer() {
        this.container = new ModuleContainer(getModId(), this::isAvailable);

        // Initialize the shared manager even if Forestry's mod
        // constructor has not run yet.
        ModuleManager moduleManager = ModuleManager.getInstance();
        ForestryAPI.moduleManager = moduleManager;
        moduleManager.registerContainers(container);
    }

    public abstract boolean isAvailable();

    public abstract IProxyCore getProxy();

    public abstract String getModId();

    /**
     * Registers the Forge lifecycle callbacks for this module container.
     * Call this from the module's constructor.
     */
    protected final void registerLifecycle(final IEventBus modEventBus) {
        modEventBus.addListener(this::onCommonSetup);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        getProxy().preInit();

        event.enqueueWork(() -> getProxy().registerModels());
    }

    @Override
    public void init() {
        container.runInit();
    }

    @Override
    public void postInit() {
        getProxy().postInit();
        container.runPostInit();
    }
}