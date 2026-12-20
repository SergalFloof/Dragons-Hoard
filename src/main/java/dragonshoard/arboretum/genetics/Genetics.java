
package dragonshoard.arboretum.genetics;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.GeneticsApi;
import dragonshoard.arboretum.api.genetics.acclimatiser.IAcclimatiserManager;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystManager;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.apiculture.genetics.BeeBreedingSystem;
import dragonshoard.arboretum.apiculture.genetics.gui.analyst.AnalystPagePlugin;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.machines.errors.ErrorStateRegistry;
import dragonshoard.arboretum.core.modules.BlankModuleContainer;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.core.proxy.IProxyCore;
import dragonshoard.arboretum.core.render.ForestryResourceManager;
import dragonshoard.arboretum.genetics.config.ConfigHandler;
import dragonshoard.arboretum.genetics.config.ConfigurationMain;
import dragonshoard.arboretum.genetics.core.GeneticsTexture;
import dragonshoard.arboretum.genetics.genetics.TreeBreedingSystem;
import dragonshoard.arboretum.genetics.gui.Icons;
import dragonshoard.arboretum.genetics.gui.analyst.AnalystManager;
import dragonshoard.arboretum.genetics.gui.analyst.GeneticsProducePlugin;
import dragonshoard.arboretum.genetics.machine.GeneticsErrorCode;
import dragonshoard.arboretum.genetics.machine.acclimatiser.AcclimatiserManager;
import dragonshoard.arboretum.genetics.machine.sequencer.Sequencer;
import dragonshoard.arboretum.genetics.proxy.Proxy;
import dragonshoard.arboretum.genetics.proxy.ProxyClient;
import dragonshoard.arboretum.genetics.proxy.ProxyServer;
import dragonshoard.arboretum.lepidopterology.genetics.ButterflyBreedingSystem;
import dragonshoard.arboretum.lepidopterology.genetics.gui.analyst.ButterflyAnalystPagePlugin;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import javax.annotation.Nullable;

public class Genetics extends BlankModuleContainer {

    public static Genetics instance;

    public static Proxy proxy = DistExecutor.safeRunForDist(
            () -> ProxyClient::new,
            () -> ProxyServer::new
    );
    
    public static ButterflyBreedingSystem butterflyBreedingSystem;

    @Nullable
    private static IAnalystManager analystManager;

    @Nullable
    private static IAcclimatiserManager acclimatiserManager;

    @Nullable
    private static Icons icons;

    public Genetics(final IEventBus modEventBus) {
        super();

        instance = this;

        // Register Genetics machine settings before any machine block entity
        // can construct its logic and read these values.
        ConfigHandler geneticsConfig = new ConfigHandler("arboretum/genetics/main.toml");
        geneticsConfig.addConfigurable(new ConfigurationMain());
        geneticsConfig.register();

        registerLifecycle(modEventBus);
        modEventBus.addListener(this::onGeneticsCommonSetup);
    }

    public static IAnalystManager getAnalystManager() {
        return Preconditions.checkNotNull(analystManager);
    }

    public static IAcclimatiserManager getAcclimatiserManager() {
        return Preconditions.checkNotNull(acclimatiserManager);
    }

    public static Icons getIcons() {
        return Preconditions.checkNotNull(icons);
    }

    private void onGeneticsCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
        	if (ButterflyManager.butterflyRoot != null) {
        	    butterflyBreedingSystem = new ButterflyBreedingSystem();

        	    ForestryManagerBase
        	            .getManager(ManagerGenetics.class)
        	            .registerBreedingSystem(butterflyBreedingSystem);
        	}
            if (TreeManager.treeRoot != null) {
                TreeBreedingSystem treeBreedingSystem =
                        new TreeBreedingSystem();

                ForestryManagerBase
                        .getManager(ManagerGenetics.class)
                        .registerBreedingSystem(treeBreedingSystem);
            }

            AnalystManager analystManager = new AnalystManager();

            Genetics.analystManager =
                    GeneticsApi.analystManager = analystManager;
            analystManager.registerAnalystPagePlugin(
                    new AnalystPagePlugin()
                    
            );
            analystManager.registerAnalystPagePlugin(
                    new ButterflyAnalystPagePlugin()
            );

            AcclimatiserManager acclimatiserManager =
                    new AcclimatiserManager();

            Genetics.acclimatiserManager =
                    GeneticsApi.acclimatiserManager = acclimatiserManager;

            analystManager.registerProducePlugin(
                    new GeneticsProducePlugin()
            );

            Genetics.icons = new Icons();

            for (GeneticsErrorCode errorCode : GeneticsErrorCode.values()) {
                ErrorStateRegistry.registerErrorState(errorCode);
            }

            DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT,
                    () -> this::initializeClientResources
            );
            if (BeeManager.beeRoot != null) {
                BeeBreedingSystem beeBreedingSystem =
                        new BeeBreedingSystem();

                ForestryManagerBase
                        .getManager(ManagerGenetics.class)
                        .registerBreedingSystem(beeBreedingSystem);
            }
        });
    }

    @OnlyIn(Dist.CLIENT)
    private void initializeClientResources() {
        GeneticsTexture.dnaIcon =
                ForestryResourceManager.getInstance()
                        .getItemSprite(Constants.ASSETS, "dna");

        Sequencer.fxSeqA =
                ForestryResourceManager.getInstance()
                        .getBlockSprite(Constants.ASSETS, "fx/sequencer.a");

        Sequencer.fxSeqG =
                ForestryResourceManager.getInstance()
                        .getBlockSprite(Constants.ASSETS, "fx/sequencer.g");

        Sequencer.fxSeqT =
                ForestryResourceManager.getInstance()
                        .getBlockSprite(Constants.ASSETS, "fx/sequencer.t");

        Sequencer.fxSeqC =
                ForestryResourceManager.getInstance()
                        .getBlockSprite(Constants.ASSETS, "fx/sequencer.c");
    }

    @Override
    public IProxyCore getProxy() {
        return proxy;
    }

    @Override
    public String getModId() {
        return Constants.GENETICS_MOD_ID;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
