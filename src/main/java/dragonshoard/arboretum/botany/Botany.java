
package dragonshoard.arboretum.botany;

import dragonshoard.arboretum.api.botany.BotanyAPI;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.genetics.GeneticsApi;
import dragonshoard.arboretum.api.genetics.acclimatiser.IAcclimatiserManager;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystManager;
import dragonshoard.arboretum.botany.genetics.FlowerFactory;
import dragonshoard.arboretum.botany.genetics.TolerancePh;
import dragonshoard.arboretum.botany.genetics.gui.analyst.FlowerAnalystPagePlugin;
import dragonshoard.arboretum.botany.proxy.Proxy;
import dragonshoard.arboretum.botany.proxy.ProxyClient;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.modules.BlankModuleContainer;
import dragonshoard.arboretum.core.modules.BotanyModuleUIDs;
import dragonshoard.arboretum.core.proxy.IProxyCore;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

public class Botany extends BlankModuleContainer {

    public static final float AGE_CHANCE = 0.2f;

    public static Botany instance;

    public static Proxy proxy = DistExecutor.safeRunForDist(
            () -> ProxyClient::new,
            () -> Proxy::new
    );

    public Botany(IEventBus modEventBus) {
        super();

        instance = this;

        // Initialize the flower factory before flower blocks are registered.
        BotanyAPI.flowerFactory = new FlowerFactory();

        registerLifecycle(modEventBus);
        modEventBus.addListener(this::onBotanyCommonSetup);
    }

    private void onBotanyCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            IAnalystManager analystManager = GeneticsApi.analystManager;

            if (analystManager != null) {
                analystManager.registerAnalystPagePlugin(
                        new FlowerAnalystPagePlugin()
                );
            }

            if (ForestryAPI.moduleManager != null
                    && ForestryAPI.moduleManager.isModuleEnabled(
                            Constants.BOTANY_MOD_ID,
                            BotanyModuleUIDs.FLOWERS
                    )) {

                IAcclimatiserManager acclimatiserManager =
                        GeneticsApi.acclimatiserManager;

                if (acclimatiserManager != null) {
                    acclimatiserManager.addTolerance(
                            EnumFlowerChromosome.HUMIDITY_TOLERANCE,
                            acclimatiserManager.getHumidityToleranceType()
                    );

                    acclimatiserManager.addTolerance(
                            EnumFlowerChromosome.TEMPERATURE_TOLERANCE,
                            acclimatiserManager.getTemperatureToleranceType()
                    );

                    acclimatiserManager.addTolerance(
                            EnumFlowerChromosome.PH_TOLERANCE,
                            new TolerancePh()
                    );
                }
            }
        });
    }

    @Override
    public IProxyCore getProxy() {
        return proxy;
    }

    @Override
    public String getModId() {
        return Constants.BOTANY_MOD_ID;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
