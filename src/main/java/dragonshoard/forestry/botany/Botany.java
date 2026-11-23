
package dragonshoard.forestry.botany;

import dragonshoard.binnie.core.BinnieCore;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.botany.genetics.gui.analyst.FlowerAnalystPagePlugin;
import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.genetics.GeneticsApi;
import dragonshoard.forestry.api.genetics.acclimatiser.IAcclimatiserManager;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;
import dragonshoard.forestry.botany.genetics.TolerancePh;
import dragonshoard.forestry.botany.gui.BotanyGUI;
import dragonshoard.forestry.botany.proxy.Proxy;
import dragonshoard.forestry.core.modules.BlankModuleContainer;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.core.proxy.IProxyCore;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

public class Botany extends BlankModuleContainer {

    public static final float AGE_CHANCE = 0.2f;

    public static Botany instance;
    public static Proxy proxy = new Proxy();

    public Botany(IEventBus modEventBus) {
        super();

        instance = this;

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
    protected void registerModules() {
    }

    @Override
    public IBinnieGUID[] getGUIDs() {
        return BotanyGUI.values();
    }

    @Override
    public Class<?>[] getConfigs() {
        return new Class<?>[0];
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
        return BinnieCore.isBotanyActive();
    }
}
