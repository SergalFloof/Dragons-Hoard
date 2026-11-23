
package dragonshoard.forestry.genetics;

import com.google.common.base.Preconditions;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.binnie.core.network.BinniePacketHandler;
import dragonshoard.binnie.core.network.IPacketID;

import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.GeneticsApi;
import dragonshoard.forestry.api.genetics.acclimatiser.IAcclimatiserManager;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.machines.errors.ErrorStateRegistry;
import dragonshoard.forestry.core.modules.BlankModuleContainer;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.proxy.IProxyCore;
import dragonshoard.forestry.core.render.ForestryResourceManager;
import dragonshoard.forestry.genetics.core.GeneticsGUI;

import dragonshoard.forestry.genetics.core.GeneticsTexture;
import dragonshoard.forestry.genetics.genetics.TreeBreedingSystem;
import dragonshoard.forestry.genetics.gui.Icons;
import dragonshoard.forestry.genetics.gui.analyst.AnalystManager;
import dragonshoard.forestry.genetics.gui.analyst.GeneticsProducePlugin;
import dragonshoard.forestry.genetics.machine.GeneticsErrorCode;
import dragonshoard.forestry.genetics.machine.acclimatiser.AcclimatiserManager;
import dragonshoard.forestry.genetics.machine.sequencer.Sequencer;
import dragonshoard.forestry.genetics.proxy.Proxy;
import dragonshoard.forestry.genetics.proxy.ProxyClient;
import dragonshoard.forestry.genetics.proxy.ProxyServer;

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

    @Nullable
    private static IAnalystManager analystManager;

    @Nullable
    private static IAcclimatiserManager acclimatiserManager;

    @Nullable
    private static Icons icons;

    public Genetics(final IEventBus modEventBus) {
        super();

        instance = this;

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
        });
    }

    @OnlyIn(Dist.CLIENT)
    private void initializeClientResources() {
        GeneticsTexture.dnaIcon =
                ForestryResourceManager.getInstance()
                        .getItemSprite(this, "dna");

        Sequencer.fxSeqA =
                ForestryResourceManager.getInstance()
                        .getBlockSprite(this, "fx/sequencer.a");

        Sequencer.fxSeqG =
                ForestryResourceManager.getInstance()
                        .getBlockSprite(this, "fx/sequencer.g");

        Sequencer.fxSeqT =
                ForestryResourceManager.getInstance()
                        .getBlockSprite(this, "fx/sequencer.t");

        Sequencer.fxSeqC =
                ForestryResourceManager.getInstance()
                        .getBlockSprite(this, "fx/sequencer.c");
    }

    @Override
    protected void registerModules() {
    }

    @Override
    public IBinnieGUID[] getGUIDs() {
        return GeneticsGUI.values();
    }

    @Override
    public IPacketID[] getPacketIDs() {
        return GeneticsPacket.values();
    }

    @Override
    public String getChannel() {
        return "GEN";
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
    protected Class<? extends BinniePacketHandler> getPacketHandler() {
        return PacketHandler.class;
    }

    @Override
    public boolean isAvailable() {
        return BinnieCore.isGeneticsActive();
    }

    public static class PacketHandler extends BinniePacketHandler {

        public PacketHandler() {
            super(Genetics.instance);
        }
    }
}
