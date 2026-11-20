
package dragonshoard.binnie.botany;

import dragonshoard.binnie.botany.api.genetics.EnumFlowerChromosome;
import dragonshoard.binnie.botany.genetics.TolerancePh;
import dragonshoard.binnie.botany.genetics.gui.analyst.FlowerAnalystPagePlugin;
import dragonshoard.binnie.botany.gui.BotanyGUI;
import dragonshoard.binnie.botany.network.PacketID;
import dragonshoard.binnie.botany.proxy.Proxy;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.gui.IBinnieGUID;
import dragonshoard.binnie.core.modules.BlankModuleContainer;
import dragonshoard.binnie.core.modules.BotanyModuleUIDs;
import dragonshoard.binnie.core.network.BinniePacketHandler;
import dragonshoard.binnie.core.network.IPacketID;
import dragonshoard.binnie.core.proxy.IProxyCore;

import dragonshoard.binnie.genetics.api.GeneticsApi;
import dragonshoard.binnie.genetics.api.acclimatiser.IAcclimatiserManager;
import dragonshoard.binnie.genetics.api.analyst.IAnalystManager;

import dragonshoard.forestry.api.core.ForestryAPI;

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
    public IPacketID[] getPacketIDs() {
        return PacketID.values();
    }

    @Override
    public IProxyCore getProxy() {
        return proxy;
    }

    @Override
    public String getChannel() {
        return "BOT";
    }

    @Override
    public String getModId() {
        return Constants.BOTANY_MOD_ID;
    }

    @Override
    protected Class<? extends BinniePacketHandler> getPacketHandler() {
        return PacketHandler.class;
    }

    @Override
    public boolean isAvailable() {
        return BinnieCore.isBotanyActive();
    }

    public static class PacketHandler extends BinniePacketHandler {

        public PacketHandler() {
            super(Botany.instance);
        }
    }
}
