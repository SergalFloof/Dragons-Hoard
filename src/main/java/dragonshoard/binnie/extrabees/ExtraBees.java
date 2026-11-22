package dragonshoard.binnie.extrabees;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.binnie.core.api.genetics.IBreedingSystem;
import dragonshoard.binnie.core.gui.BinnieGUIHandler;
import dragonshoard.binnie.core.network.BinniePacketHandler;
import dragonshoard.binnie.extrabees.genetics.BeeBreedingSystem;
import dragonshoard.binnie.extrabees.genetics.gui.analyst.AnalystPagePlugin;
import dragonshoard.binnie.extrabees.gui.ExtraBeesGUID;
import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.binnie.extrabees.proxy.ExtraBeesCommonProxy;
import dragonshoard.binnie.extrabees.utils.config.ConfigHandler;
import dragonshoard.binnie.extrabees.utils.config.ConfigurationMain;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.core.modules.BlankModuleContainer;
import dragonshoard.forestry.core.proxy.IProxyCore;
import dragonshoard.forestry.genetics.api.GeneticsApi;
import dragonshoard.forestry.genetics.api.analyst.IAnalystManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;

import java.io.File;

@Mod(
	modid = ExtraBees.MODID,
	name = "Binnie's Extra Bees",
	version = "@VERSION@",
	acceptedMinecraftVersions = Constants.ACCEPTED_MINECRAFT_VERSIONS,
	dependencies = "required-after:" + Constants.CORE_MOD_ID
)
public class ExtraBees extends BlankModuleContainer {

	public static final String MODID = "extrabees";

	@Mod.Instance(MODID)
	public static ExtraBees instance;

	@SidedProxy(clientSide = "dragonshoard.binnie.extrabees.proxy.ExtraBeesClientProxy", serverSide = "dragonshoard.binnie.extrabees.proxy.ExtraBeesCommonProxy")
	public static ExtraBeesCommonProxy proxy;

	public static IBreedingSystem beeBreedingSystem;

	public ExtraBees() {
		super();
		MinecraftForge.EVENT_BUS.register(ModuleCore.class);
	}

	public static ConfigHandler configHandler;

	@Mod.EventHandler
	public void preInit(final FMLPreInitializationEvent event) {
		super.preInit(event);
		File configFile = new File(event.getModConfigurationDirectory(), "forestry/extrabees/main.conf");
		configHandler = new ConfigHandler(configFile);
		configHandler.addConfigurable(new ConfigurationMain());

		NetworkRegistry.INSTANCE.registerGuiHandler(this, new BinnieGUIHandler(ExtraBeesGUID.values()));

		if (BeeManager.beeRoot != null) {
			beeBreedingSystem = new BeeBreedingSystem();
			dragonshoard.binnie.GENETICS.registerBreedingSystem(beeBreedingSystem);
		}

		IAnalystManager analystManager = GeneticsApi.analystManager;
		if (analystManager != null) {
			analystManager.registerAnalystPagePlugin(new AnalystPagePlugin());
		}
	}

	@Mod.EventHandler
	public void init(final FMLInitializationEvent evt) {
		super.init(evt);
		configHandler.reload(true);
	}

	@Override
	protected void registerModules() {

	}

	@Override
	public boolean isAvailable() {
		return true;
	}

	@Override
	public String getChannel() {
		return "EB";
	}

	@Override
	public IProxyCore getProxy() {
		return proxy;
	}

	@Override
	public String getModId() {
		return Constants.EXTRA_BEES_MOD_ID;
	}

	@Override
	public IBinnieGUID[] getGUIDs() {
		return ExtraBeesGUID.values();
	}

	@Override
	protected Class<? extends BinniePacketHandler> getPacketHandler() {
		return PacketHandler.class;
	}

	public static class PacketHandler extends BinniePacketHandler {
		public PacketHandler() {
			super(ExtraBees.instance);
		}
	}
}
