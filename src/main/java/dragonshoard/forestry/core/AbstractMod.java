
package dragonshoard.forestry.core;

import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.modules.IModuleLifecycle;
import dragonshoard.forestry.core.proxy.IProxyCore;

import com.google.common.base.Preconditions;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractMod implements IModuleLifecycle {

    protected final List<IModuleLifecycle> modules;

    public AbstractMod() {
        this.modules = new ArrayList<>();
        BinnieCore.registerMod(this);
        MinecraftForge.EVENT_BUS.register(this);
    }

    protected abstract void registerModules();

    public abstract boolean isAvailable();

    public IBinnieGUID[] getGUIDs() {
        return new IBinnieGUID[0];
    }

    public Class<?>[] getConfigs() {
        return new Class<?>[0];
    }

    public abstract IProxyCore getProxy();

    public abstract String getModId();

    public Object getMod() {
        return this;
    }

    @Override
    public void preInit() {
    }

    @Override
    public void init() {
        getProxy().init();

        for (IModuleLifecycle module : modules) {
            module.init();
        }

        getProxy().registerItemAndBlockColors();
    }

    @Override
    public void postInit() {
        getProxy().postInit();

        for (IModuleLifecycle module : modules) {
            module.postInit();
        }
    }

    protected final void addModule(final IModuleLifecycle module) {
        modules.add(module);
        MinecraftForge.EVENT_BUS.register(module);
    }

    /**
     * Registers the Forge lifecycle callbacks for this mod.
     * Call this from the mod's constructor.
     */
    protected final void registerLifecycle(final IEventBus modEventBus) {
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::onLoadComplete);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        getProxy().setMod(this);
        registerModules();

        for (Class<?> config : getConfigs()) {
            // Configuration registration is handled by the migrated
            // configuration system.
        }

        getProxy().preInit();

        for (IModuleLifecycle module : modules) {
            module.preInit();
        }

        event.enqueueWork(() -> getProxy().registerModels());
    }

    private void onLoadComplete(final FMLLoadCompleteEvent event) {
        for (IModuleLifecycle module : modules) {
            module.postInit();
        }
    }
}
