
package dragonshoard.binnie.core;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.config.TemporaryModDisable;
import dragonshoard.forestry.registration.MachineRegistrationDebug;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.CORE_MOD_ID)
public final class BinnieCore {


    public BinnieCore() {
    	
    	if (TemporaryModDisable.BINNIE_CORE) {
    	    MachineRegistrationDebug.log(
    	            "TEMPORARY DISABLE: BinnieCore constructor setup skipped."
    	    );
    	    return;
    	}
        IEventBus modEventBus = FMLJavaModLoadingContext
                .get()
                .getModEventBus();

        modEventBus.addListener(this::commonSetup);

    }

    public static boolean isApicultureActive() {
        return ForestryAPI.moduleManager != null
                && ForestryAPI.moduleManager.isModuleEnabled(
                        "forestry",
                        "apiculture"
                );
    }

    public static boolean isExtraBeesActive() {
        return !TemporaryModDisable.BINNIE_CORE
                && !TemporaryModDisable.EXTRA_BEES
                && Config.extraBees
                && isApicultureActive();
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        if (!isExtraBeesActive()) {
            return;
        }
    }
}
