
package dragonshoard.binnie.core;

import dragonshoard.binnie.core.integration.extrabees.ExtraBeesIntegration;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.CORE_MOD_ID)
public final class BinnieCore {

    private ExtraBeesIntegration extraBeesIntegration;

    public BinnieCore() {
        IEventBus modEventBus = FMLJavaModLoadingContext
                .get()
                .getModEventBus();

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::loadComplete);
    }

    public static boolean isApicultureActive() {
        return ForestryAPI.moduleManager != null
                && ForestryAPI.moduleManager.isModuleEnabled(
                        "forestry",
                        "apiculture"
                );
    }

    public static boolean isExtraBeesActive() {
        return Config.extraBees
                && ExtraBeesIntegration.isLoaded()
                && isApicultureActive();
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        if (!isExtraBeesActive()) {
            return;
        }

        extraBeesIntegration = new ExtraBeesIntegration();

        extraBeesIntegration.preInit();

        event.enqueueWork(() -> extraBeesIntegration.init());
    }

    private void loadComplete(final FMLLoadCompleteEvent event) {
        if (extraBeesIntegration != null) {
            extraBeesIntegration.postInit();
        }
    }
}
