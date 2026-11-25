
package dragonshoard.forestry.core;

import dragonshoard.forestry.core.modules.IModuleLifecycle;
import dragonshoard.forestry.core.proxy.IProxyCore;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;

public abstract class AbstractMod implements IModuleLifecycle {


    public AbstractMod() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    public abstract boolean isAvailable();


    public abstract IProxyCore getProxy();

    public abstract String getModId();


    @Override
    public void preInit() {
    }

    @Override
    public void init() {
        getProxy().init();


        getProxy().registerItemAndBlockColors();
    }

    @Override
    public void postInit() {
        getProxy().postInit();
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


        getProxy().preInit();


        event.enqueueWork(() -> getProxy().registerModels());
    }

    private void onLoadComplete(final FMLLoadCompleteEvent event) {
        
    }
}
