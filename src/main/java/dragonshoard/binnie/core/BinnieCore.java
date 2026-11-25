
package dragonshoard.binnie.core;

import com.google.common.base.Preconditions;

import dragonshoard.binnie.core.integration.extrabees.ExtraBeesIntegration;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.AbstractMod;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.BinnieCoreGUI;
import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.proxy.IProxyCore;
import dragonshoard.forestry.core.proxy.Proxies;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.CORE_MOD_ID)
public final class BinnieCore extends AbstractMod {

    /*
     * Shared managers formerly held by Binnie.java.
     */
    

    private static BinnieCore instance;

    public BinnieCore() {
        super();
        instance = this;

        registerLifecycle(
                FMLJavaModLoadingContext
                        .get()
                        .getModEventBus()
        );
    }

    public static BinnieCore getInstance() {
        return Preconditions.checkNotNull(instance);
    }

    public static IProxyCore getBinnieProxy() {
        return Proxies.common;
    }

    public static boolean isLepidopteryActive() {
        return ForestryAPI.moduleManager != null
                && ForestryAPI.moduleManager.isModuleEnabled(
                        "forestry",
                        "lepidopterology"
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

    public static boolean isExtraTreesActive() {
        return Config.extraTrees;
    }


    @Override
    protected void registerModules() {

 

        if (isExtraBeesActive()) {
            addModule(new ExtraBeesIntegration());
        }
    }

    @Override
    public IBinnieGUID[] getGUIDs() {
        return BinnieCoreGUI.values();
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
