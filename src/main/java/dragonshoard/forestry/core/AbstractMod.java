
package dragonshoard.forestry.core;

import dragonshoard.forestry.core.modules.IModuleLifecycle;
import dragonshoard.forestry.core.proxy.IProxyCore;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

public abstract class AbstractMod implements IModuleLifecycle {

    public abstract boolean isAvailable();


    public abstract IProxyCore getProxy();

    public abstract String getModId();


    @Override
    public void init() {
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
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        getProxy().setMod(this);


        getProxy().preInit();


        event.enqueueWork(() -> getProxy().registerModels());
    }
}
