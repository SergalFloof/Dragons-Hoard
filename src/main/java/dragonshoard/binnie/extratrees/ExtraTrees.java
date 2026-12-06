
package dragonshoard.binnie.extratrees;

import dragonshoard.binnie.extratrees.blocks.decor.BlockHedgeRegistration;
import dragonshoard.binnie.extratrees.config.ConfigurationMain;
import dragonshoard.binnie.extratrees.genetics.MothBreedingSystem;
import dragonshoard.binnie.extratrees.genetics.gui.analyst.TreeAnalystPagePlugin;
import dragonshoard.binnie.extratrees.genetics.gui.analyst.TreeProducePlugin;
import dragonshoard.binnie.extratrees.machines.ExtraTreesErrorCode;
import dragonshoard.binnie.extratrees.modules.ModuleWood;
import dragonshoard.binnie.extratrees.proxy.Proxy;
import dragonshoard.binnie.extratrees.proxy.ProxyClient;
import dragonshoard.binnie.extratrees.proxy.ProxyServer;
import dragonshoard.binnie.extratrees.registration.ExtraTreesBlockRegistration;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.genetics.GeneticsApi;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.machines.errors.ErrorStateRegistry;
import dragonshoard.forestry.core.modules.BlankModuleContainer;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.proxy.IProxyCore;
import dragonshoard.forestry.lepidopterology.genetics.gui.analyst.ButterflyAnalystPagePlugin;
import dragonshoard.forestry.core.config.TemporaryModDisable;
import dragonshoard.forestry.registration.MachineRegistrationDebug;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.EXTRA_TREES_MOD_ID)
public class ExtraTrees extends BlankModuleContainer {

    public static ExtraTrees instance;

    public static Proxy proxy;

    public static IBreedingSystem mothBreedingSystem;

    private final ConfigurationMain configuration;

    public ExtraTrees() {
        super();
        
        if (TemporaryModDisable.EXTRA_TREES) {
            configuration = null;

            MachineRegistrationDebug.log(
                    "TEMPORARY DISABLE: ExtraTrees constructor setup skipped."
            );

            return;
        }

        IEventBus modEventBus =
                FMLJavaModLoadingContext.get().getModEventBus();

        instance = this;

        proxy = DistExecutor.safeRunForDist(
                () -> ProxyClient::new,
                () -> ProxyServer::new
        );

        MinecraftForge.EVENT_BUS.register(ModuleWood.class);

        configuration = new ConfigurationMain(container);
        modEventBus.addListener(this::onConfigLoading);
        modEventBus.addListener(this::onConfigReloading);

        
        BlockHedgeRegistration.register(modEventBus);
        ExtraTreesBlockRegistration.register(modEventBus);

        registerLifecycle(modEventBus);

        modEventBus.addListener(this::onExtraTreesCommonSetup);
        modEventBus.addListener(this::onConfigLoading);
    }

    private void onExtraTreesCommonSetup(
            final FMLCommonSetupEvent event
    ) {
        event.enqueueWork(() -> {
            if (ButterflyManager.butterflyRoot != null) {
                mothBreedingSystem = new MothBreedingSystem();

                ForestryManagerBase.getManager(ManagerGenetics.class).registerBreedingSystem(
                        mothBreedingSystem
                );
            }

            IAnalystManager analystManager =
                    GeneticsApi.analystManager;

            if (analystManager != null) {
                analystManager.registerAnalystPagePlugin(
                        new TreeAnalystPagePlugin()
                );

                analystManager.registerAnalystPagePlugin(
                        new ButterflyAnalystPagePlugin()
                );

                analystManager.registerProducePlugin(
                        new TreeProducePlugin()
                );
            }

            for (ExtraTreesErrorCode errorCode :
                    ExtraTreesErrorCode.values()) {
                ErrorStateRegistry.registerErrorState(errorCode);
            }
        });
    }

    private void onConfigLoading(final ModConfigEvent.Loading event) {
        if (configuration.isConfig(event.getConfig())) {
            configuration.loadConfig();
        }
    }
    
    private void onConfigReloading(final ModConfigEvent.Reloading event) {
        if (configuration.isConfig(event.getConfig())) {
            configuration.loadConfig();
        }
    }


    @Override
    public IProxyCore getProxy() {
        return proxy;
    }

    @Override
    public String getModId() {
        return Constants.EXTRA_TREES_MOD_ID;
    }

    @Override
    public boolean isAvailable() {
        return !TemporaryModDisable.EXTRA_TREES;
    }
}
