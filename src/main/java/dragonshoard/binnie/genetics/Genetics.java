package dragonshoard.binnie.genetics;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.machines.errors.ErrorStateRegistry;
import dragonshoard.binnie.core.network.BinniePacketHandler;
import dragonshoard.binnie.core.network.IPacketID;
import dragonshoard.binnie.genetics.api.GeneticsApi;
import dragonshoard.binnie.genetics.api.acclimatiser.IAcclimatiserManager;
import dragonshoard.binnie.genetics.api.analyst.IAnalystManager;
import dragonshoard.binnie.genetics.config.ConfigHandler;
import dragonshoard.binnie.genetics.config.ConfigurationMain;
import dragonshoard.binnie.genetics.core.GeneticsGUI;
import dragonshoard.binnie.genetics.core.GeneticsPacket;
import dragonshoard.binnie.genetics.core.GeneticsTexture;
import dragonshoard.binnie.genetics.genetics.TreeBreedingSystem;
import dragonshoard.binnie.genetics.gui.Icons;
import dragonshoard.binnie.genetics.gui.analyst.AnalystManager;
import dragonshoard.binnie.genetics.gui.analyst.GeneticsProducePlugin;
import dragonshoard.binnie.genetics.item.ItemPunnettSquare;
import dragonshoard.binnie.genetics.machine.GeneticsErrorCode;
import dragonshoard.binnie.genetics.machine.acclimatiser.AcclimatiserManager;
import dragonshoard.binnie.genetics.machine.sequencer.Sequencer;
import dragonshoard.binnie.genetics.proxy.Proxy;
import com.google.common.base.Preconditions;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.core.modules.BlankModuleContainer;
import dragonshoard.forestry.core.proxy.IProxyCore;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import javax.annotation.Nullable;
import java.io.File;

@Mod(
	modid = Constants.GENETICS_MOD_ID,
	name = "Binnie's Genetics",
	version = "@VERSION@",
	acceptedMinecraftVersions = Constants.ACCEPTED_MINECRAFT_VERSIONS,
	dependencies = "required-after:" + Constants.CORE_MOD_ID
)
public class Genetics extends BlankModuleContainer {
	@Mod.Instance(Constants.GENETICS_MOD_ID)
	public static Genetics instance;
	@SidedProxy(clientSide = "dragonshoard.binnie.genetics.proxy.ProxyClient", serverSide = "dragonshoard.binnie.genetics.proxy.ProxyServer")
	public static Proxy proxy;
	@Nullable
	private static IAnalystManager analystManager;
	@Nullable
	private static IAcclimatiserManager acclimatiserManager;
	@Nullable
	private static Icons icons;

	public static ConfigHandler configHandler;

	public static IAnalystManager getAnalystManager() {
		Preconditions.checkNotNull(analystManager);
		return analystManager;
	}

	public static IAcclimatiserManager getAcclimatiserManager() {
		Preconditions.checkNotNull(acclimatiserManager);
		return acclimatiserManager;
	}

	public static Icons getIcons() {
		Preconditions.checkNotNull(icons);
		return icons;
	}

	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent evt) {
		File configFile = new File(evt.getModConfigurationDirectory(), "forestry/genetics/main.conf");
		configHandler = new ConfigHandler(configFile);
		configHandler.addConfigurable(new ConfigurationMain());


		if (TreeManager.treeRoot != null) {
			TreeBreedingSystem treeBreedingSystem = new TreeBreedingSystem();
			dragonshoard.binnie.GENETICS.registerBreedingSystem(treeBreedingSystem);
		}

		proxy.registerItem(new ItemPunnettSquare());
		super.preInit(evt);

		GeneticsTexture.dnaIcon = ForestryResourceManager.getInstance().getItemSprite(Genetics.instance, "dna");
		Sequencer.fxSeqA = ForestryResourceManager.getInstance().getBlockSprite(Genetics.instance, "fx/sequencer.a");
		Sequencer.fxSeqG = ForestryResourceManager.getInstance().getBlockSprite(Genetics.instance, "fx/sequencer.g");
		Sequencer.fxSeqT = ForestryResourceManager.getInstance().getBlockSprite(Genetics.instance, "fx/sequencer.t");
		Sequencer.fxSeqC = ForestryResourceManager.getInstance().getBlockSprite(Genetics.instance, "fx/sequencer.c");

		AnalystManager analystManager = new AnalystManager();
		Genetics.analystManager = GeneticsApi.analystManager = analystManager;
		AcclimatiserManager acclimatiserManager = new AcclimatiserManager();
		Genetics.acclimatiserManager = GeneticsApi.acclimatiserManager = acclimatiserManager;

		analystManager.registerProducePlugin(new GeneticsProducePlugin());

		Genetics.icons = new Icons();

		for (GeneticsErrorCode errorCode : GeneticsErrorCode.values()) {
			ErrorStateRegistry.registerErrorState(errorCode);
		}
	}

	@Mod.EventHandler
	public void init(FMLInitializationEvent evt) {
		super.init(evt);
		configHandler.reload(true);
	}

	@Mod.EventHandler
	public void postInit(FMLPostInitializationEvent evt) {
		super.postInit(evt);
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
		return Genetics.proxy;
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
