
package dragonshoard.binnie.core;


import dragonshoard.binnie.core.integration.extrabees.ExtraBeesIntegration;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.AbstractMod;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.CoreGUI;
import dragonshoard.forestry.core.gui.IGUID;
import dragonshoard.forestry.core.proxy.IProxyCore;
import dragonshoard.forestry.core.proxy.Proxies;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.CORE_MOD_ID)
public final class BinnieCore extends AbstractMod {

    /*
     * Shared managers formerly held by Binnie.java.
     */
    

    public BinnieCore() {
        super();

        registerLifecycle(
                FMLJavaModLoadingContext
                        .get()
                        .getModEventBus()
        );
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


    @Override
    protected void registerModules() {

 

        if (isExtraBeesActive()) {
            addModule(new ExtraBeesIntegration());
        }
    }

    @Override
    public IGUID[] getGUIDs() {
        return CoreGUI.values();
    }

    @Override
    public IProxyCore getProxy() {
        return Proxies.common;
    }

    @Override
    public String getModId() {
        return Constants.CORE_MOD_ID;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
