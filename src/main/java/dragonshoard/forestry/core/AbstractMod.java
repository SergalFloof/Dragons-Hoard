
package dragonshoard.forestry.core;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.binnie.core.network.BinniePacketHandler;
import dragonshoard.binnie.core.network.IPacketID;
import dragonshoard.binnie.core.network.IPacketProvider;
import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.modules.IModuleLifecycle;
import dragonshoard.forestry.core.proxy.IProxyCore;

import com.google.common.base.Preconditions;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.network.NetworkRegistry.ChannelBuilder;
import net.minecraftforge.network.simple.SimpleChannel;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractMod implements IPacketProvider, IModuleLifecycle {

    protected final List<IModuleLifecycle> modules;

    @Nullable
    private SimpleChannel wrapper;

    public AbstractMod() {
        this.modules = new ArrayList<>();
        BinnieCore.registerMod(this);
        MinecraftForge.EVENT_BUS.register(this);
    }

    protected abstract void registerModules();

    public abstract boolean isAvailable();

    public abstract String getChannel();

    @Override
    public IPacketID[] getPacketIDs() {
        return new IPacketID[0];
    }

    public IBinnieGUID[] getGUIDs() {
        return new IBinnieGUID[0];
    }

    public Class<?>[] getConfigs() {
        return new Class<?>[0];
    }

    public abstract IProxyCore getProxy();

    public abstract String getModId();

    public SimpleChannel getNetworkWrapper() {
        Preconditions.checkState(
                wrapper != null,
                "Tried to get network wrapper before it has been initialized."
        );
        return wrapper;
    }

    protected abstract Class<? extends BinniePacketHandler> getPacketHandler();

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

    protected final void addModule(final IModuleLifecycle init) {
        modules.add(init);
        MinecraftForge.EVENT_BUS.register(init);
    }

    /**
     * Registers the modern Forge lifecycle callbacks for this mod.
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
            // Register configuration using the migrated configuration manager.
            // The old dragonshoard.binnie.CONFIGURATION API must be migrated separately.
        }

        getProxy().preInit();

        for (IModuleLifecycle module : modules) {
            module.preInit();
        }

        event.enqueueWork(() -> {
            wrapper = ChannelBuilder.named(
            		new net.minecraft.resources.ResourceLocation(
            		        getModId(),
            		        getChannel()
            		)
            ).simpleChannel();

            getProxy().registerModels();
        });
    }

    private void onLoadComplete(final FMLLoadCompleteEvent event) {
        for (IModuleLifecycle module : modules) {
            module.postInit();
        }
    }
}
