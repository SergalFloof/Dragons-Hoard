
package dragonshoard.binnie.core;

import com.google.common.base.Preconditions;

import dragonshoard.binnie.core.integration.extrabees.ExtraBeesIntegration;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.AbstractMod;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.fluids.ManagerLiquid;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.gui.BinnieCoreGUI;
import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.gui.minecraft.ModuleCraftGUI;
import dragonshoard.forestry.core.machines.MachineGroup;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.errors.CoreErrorCode;
import dragonshoard.forestry.core.machines.errors.ErrorStateRegistry;
import dragonshoard.forestry.core.machines.storage.ModuleStorage;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.proxy.IProxyCore;
import dragonshoard.forestry.core.proxy.Proxies;
import dragonshoard.forestry.core.items.ModuleItems;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.CORE_MOD_ID)
public final class BinnieCore extends AbstractMod {

    /*
     * Shared managers formerly held by Binnie.java.
     */
    public static final ManagerGenetics GENETICS =
            new ManagerGenetics();

    public static final ManagerLiquid LIQUID =
            new ManagerLiquid();

    public static final ManagerMachine MACHINE =
            new ManagerMachine();

    private static BinnieCore instance;

    private static MachineGroup packageCompartment;

    public BinnieCore() {
        super();

        IEventBus modEventBus =
                FMLJavaModLoadingContext.get().getModEventBus();

        instance = this;

        registerLifecycle(modEventBus);
    }

    public static BinnieCore getInstance() {
        return Preconditions.checkNotNull(instance);
    }

    public static IProxyCore getBinnieProxy() {
        return Proxies.common;
    }

    public static MachineGroup getPackageCompartment() {
        return Preconditions.checkNotNull(
                packageCompartment,
                "packageCompartment has not been initialized"
        );
    }

    public static void setPackageCompartment(
            final MachineGroup packageCompartment
    ) {
        BinnieCore.packageCompartment = packageCompartment;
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

    public static boolean isBotanyActive() {
        return Config.botany;
    }

    public static boolean isGeneticsActive() {
        return Config.genetics;
    }

    public static boolean isExtraBeesActive() {
        return Config.extraBees
                && ExtraBeesIntegration.isLoaded()
                && isApicultureActive();
    }

    public static boolean isExtraTreesActive() {
        return Config.extraTrees;
    }

    /*
     * Attaches the Binnie liquid registries to the mod event bus.
     * Liquid definitions must be created before this is called.
     */
    public static void register(final IEventBus modEventBus) {
        LIQUID.register(modEventBus);
    }

    @Override
    protected void registerModules() {

        // Register the shared Forestry/Binnie managers.
        for (ForestryManagerBase manager :
                ForestryManagerBase.getManagers()) {
            addModule(manager);
        }

        // Register Binnie Core modules.
        addModule(new ModuleCraftGUI());
        addModule(new ModuleStorage());
        addModule(new ModuleItems());

        if (isExtraBeesActive()) {
            addModule(new ExtraBeesIntegration());
        }

        // Register Binnie Core machine error definitions.
        for (CoreErrorCode errorCode : CoreErrorCode.values()) {
            ErrorStateRegistry.registerErrorState(errorCode);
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
