
package dragonshoard.binnie.extrabees;

import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.binnie.extrabees.proxy.ExtraBeesClientProxy;
import dragonshoard.binnie.extrabees.proxy.ExtraBeesCommonProxy;
import dragonshoard.binnie.extrabees.registration.ExtraBeesBlockEntityRegistration;
import dragonshoard.binnie.extrabees.registration.ExtraBeesBlockRegistration;
import dragonshoard.binnie.extrabees.utils.config.ConfigHandler;
import dragonshoard.binnie.extrabees.utils.config.ConfigurationMain;
import dragonshoard.forestry.core.config.TemporaryModDisable;
import dragonshoard.forestry.registration.MachineRegistrationDebug;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.genetics.GeneticsApi;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;
import dragonshoard.forestry.apiculture.genetics.BeeBreedingSystem;
import dragonshoard.forestry.apiculture.genetics.gui.analyst.AnalystPagePlugin;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.modules.BlankModuleContainer;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.proxy.IProxyCore;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ExtraBees.MODID)
public class ExtraBees extends BlankModuleContainer {

    public static final String MODID = "extrabees";

    public static ExtraBees instance;

    public static ExtraBeesCommonProxy proxy;

    public static IBreedingSystem beeBreedingSystem;

    public static ConfigHandler configHandler;

    public ExtraBees() {
        super();
        
        if (TemporaryModDisable.EXTRA_BEES) {
            MachineRegistrationDebug.log(
                    "TEMPORARY DISABLE: ExtraBees constructor setup skipped."
            );
            return;
        }

        IEventBus modEventBus =
                FMLJavaModLoadingContext.get().getModEventBus();

        instance = this;
        
        ExtraBeesBlockRegistration.register(modEventBus);
        ExtraBeesBlockEntityRegistration.register(modEventBus);

        proxy = DistExecutor.safeRunForDist(
                () -> ExtraBeesClientProxy::new,
                () -> ExtraBeesCommonProxy::new
        );

        MinecraftForge.EVENT_BUS.register(ModuleCore.class);

        registerLifecycle(modEventBus);
        modEventBus.addListener(this::onExtraBeesCommonSetup);

        configHandler = new ConfigHandler(
                "forestry/extrabees/main.toml"
        );

        configHandler.addConfigurable(new ConfigurationMain());
        configHandler.register();
    }

    private void onExtraBeesCommonSetup(
            final FMLCommonSetupEvent event
    ) {
        event.enqueueWork(() -> {
            if (BeeManager.beeRoot != null) {
                beeBreedingSystem = new BeeBreedingSystem();

                ForestryManagerBase.getManager(ManagerGenetics.class).registerBreedingSystem(
                        beeBreedingSystem
                );
            }

            IAnalystManager analystManager =
                    GeneticsApi.analystManager;

            if (analystManager != null) {
                analystManager.registerAnalystPagePlugin(
                        new AnalystPagePlugin()
                );
            }
        });
    }

    @Override
    public boolean isAvailable() {
        return !TemporaryModDisable.EXTRA_BEES;
    }

    @Override
    public IProxyCore getProxy() {
        return proxy;
    }

    @Override
    public String getModId() {
        return Constants.EXTRA_BEES_MOD_ID;
    }
}
