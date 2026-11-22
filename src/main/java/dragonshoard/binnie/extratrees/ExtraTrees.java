package dragonshoard.binnie.extratrees;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.machines.errors.ErrorStateRegistry;
import dragonshoard.binnie.core.api.genetics.IBreedingSystem;
import dragonshoard.binnie.core.network.BinniePacketHandler;
import dragonshoard.binnie.extratrees.config.ConfigurationMain;
import dragonshoard.binnie.extratrees.genetics.MothBreedingSystem;
import dragonshoard.binnie.extratrees.genetics.gui.analyst.ButterflyAnalystPagePlugin;
import dragonshoard.binnie.extratrees.genetics.gui.analyst.TreeAnalystPagePlugin;
import dragonshoard.binnie.extratrees.genetics.gui.analyst.TreeProducePlugin;
import dragonshoard.binnie.extratrees.gui.ExtraTreesGUID;
import dragonshoard.binnie.extratrees.liquid.Juice;
import dragonshoard.binnie.extratrees.machines.ExtraTreesErrorCode;
import dragonshoard.binnie.extratrees.modules.ModuleWood;
import dragonshoard.binnie.extratrees.proxy.Proxy;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.core.modules.BlankModuleContainer;
import dragonshoard.forestry.core.proxy.IProxyCore;
import dragonshoard.forestry.genetics.api.GeneticsApi;
import dragonshoard.forestry.genetics.api.analyst.IAnalystManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.oredict.OreDictionary;

@Mod(
	modid = Constants.EXTRA_TREES_MOD_ID,
	name = "Binnie's Extra Trees",
	version = "@VERSION@",
	acceptedMinecraftVersions = Constants.ACCEPTED_MINECRAFT_VERSIONS,
	dependencies = "required-after:" + Constants.CORE_MOD_ID + ';'
		+ "after:" + Constants.DESIGN_MOD_ID + ';'
)
public class ExtraTrees extends BlankModuleContainer {

	@SuppressWarnings("NullableProblems")
	@Mod.Instance(Constants.EXTRA_TREES_MOD_ID)
	public static ExtraTrees instance;

	@SuppressWarnings("NullableProblems")
	@SidedProxy(clientSide = "dragonshoard.binnie.extratrees.proxy.ProxyClient", serverSide = "dragonshoard.binnie.extratrees.proxy.ProxyServer")
	public static Proxy proxy;
	public static IBreedingSystem mothBreedingSystem;

	public ExtraTrees() {
		super();
		MinecraftForge.EVENT_BUS.register(ModuleWood.class);
	}

	@Mod.EventHandler
	public void preInit(final FMLPreInitializationEvent evt) {
		container.registerConfigHandler(new ConfigurationMain(container));
		super.preInit(evt);

		if (ButterflyManager.butterflyRoot != null) {
			mothBreedingSystem = new MothBreedingSystem();
			dragonshoard.binnie.GENETICS.registerBreedingSystem(mothBreedingSystem);
		}

		IAnalystManager analystManager = GeneticsApi.analystManager;
		if (analystManager != null) {
			analystManager.registerAnalystPagePlugin(new TreeAnalystPagePlugin());
			analystManager.registerAnalystPagePlugin(new ButterflyAnalystPagePlugin());
			analystManager.registerProducePlugin(new TreeProducePlugin());
		}

		for (ExtraTreesErrorCode errorCode : ExtraTreesErrorCode.values()) {
			ErrorStateRegistry.registerErrorState(errorCode);
		}

		for (Juice juice : Juice.values()) {
			OreDictionary.registerOre(juice.getOreDict(), BinnieCore.getGlassBottle().getContainer(juice.getType()));
		}
	}

	@Mod.EventHandler
	public void init(final FMLInitializationEvent evt) {
		super.init(evt);
	}

	@Mod.EventHandler
	public void postInit(final FMLPostInitializationEvent evt) {
		super.postInit(evt);
	}

	@Override
	protected void registerModules() {
	}

	@Override
	public IBinnieGUID[] getGUIDs() {
		return ExtraTreesGUID.values();
	}

	@Override
	public Class<?>[] getConfigs() {
		return new Class[]{ConfigurationMain.class};
	}

	@Override
	public String getChannel() {
		return "ET";
	}

	@Override
	public IProxyCore getProxy() {
		return ExtraTrees.proxy;
	}

	@Override
	public String getModId() {
		return Constants.EXTRA_TREES_MOD_ID;
	}

	@Override
	protected Class<? extends BinniePacketHandler> getPacketHandler() {
		return PacketHandler.class;
	}

	@Override
	public boolean isAvailable() {
		return BinnieCore.isExtraTreesActive();
	}

	public static class PacketHandler extends BinniePacketHandler {
		public PacketHandler() {
			super(ExtraTrees.instance);
		}
	}
}
