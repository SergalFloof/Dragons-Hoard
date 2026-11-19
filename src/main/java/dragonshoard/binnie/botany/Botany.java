package dragonshoard.binnie.botany;

import dragonshoard.binnie.botany.api.genetics.EnumFlowerChromosome;
import dragonshoard.binnie.botany.genetics.TolerancePh;
import dragonshoard.binnie.botany.genetics.gui.analyst.FlowerAnalystPagePlugin;
import dragonshoard.binnie.botany.gui.BotanyGUI;
import dragonshoard.binnie.botany.network.PacketID;
import dragonshoard.binnie.botany.proxy.Proxy;
import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.gui.IBinnieGUID;
import dragonshoard.binnie.core.modules.BlankModuleContainer;
import dragonshoard.binnie.core.modules.BotanyModuleUIDs;
import dragonshoard.binnie.core.network.BinniePacketHandler;
import dragonshoard.binnie.core.network.IPacketID;
import dragonshoard.binnie.core.proxy.IProxyCore;
import dragonshoard.binnie.genetics.api.GeneticsApi;
import dragonshoard.binnie.genetics.api.acclimatiser.IAcclimatiserManager;
import dragonshoard.binnie.genetics.api.analyst.IAnalystManager;
import dragonshoard.forestry.api.core.ForestryAPI;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(
	modid = Constants.BOTANY_MOD_ID,
	name = "Binnie's Botany",
	version = "@VERSION@",
	acceptedMinecraftVersions = Constants.ACCEPTED_MINECRAFT_VERSIONS,
	dependencies = "required-after:" + Constants.CORE_MOD_ID + ';'
		+ "after:" + Constants.GENETICS_MOD_ID + ';'
		+ "after:" + Constants.DESIGN_MOD_ID + ';'
)
public class Botany extends BlankModuleContainer {
	public static final float AGE_CHANCE = 0.2f;

	@SuppressWarnings("NullableProblems")
	@Mod.Instance(Constants.BOTANY_MOD_ID)
	public static Botany instance;
	@SuppressWarnings("NullableProblems")
	@SidedProxy(clientSide = "dragonshoard.binnie.botany.proxy.ProxyClient", serverSide = "dragonshoard.binnie.botany.proxy.ProxyServer")
	public static Proxy proxy;

	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent evt) {
		super.preInit(evt);

		IAnalystManager analystManager = GeneticsApi.analystManager;
		if (analystManager != null) {
			analystManager.registerAnalystPagePlugin(new FlowerAnalystPagePlugin());
		}

		if (ForestryAPI.moduleManager.isModuleEnabled(Constants.BOTANY_MOD_ID, BotanyModuleUIDs.FLOWERS)) {
			IAcclimatiserManager acclimatiserManager = GeneticsApi.acclimatiserManager;
			if (acclimatiserManager != null) {
				acclimatiserManager.addTolerance(EnumFlowerChromosome.HUMIDITY_TOLERANCE, acclimatiserManager.getHumidityToleranceType());
				acclimatiserManager.addTolerance(EnumFlowerChromosome.TEMPERATURE_TOLERANCE, acclimatiserManager.getTemperatureToleranceType());
				acclimatiserManager.addTolerance(EnumFlowerChromosome.PH_TOLERANCE, new TolerancePh());
			}
		}
	}

	@Mod.EventHandler
	public void init(FMLInitializationEvent evt) {
		super.init(evt);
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
		return BotanyGUI.values();
	}

	@Override
	public Class<?>[] getConfigs() {
		return new Class[0];
	}

	@Override
	public IPacketID[] getPacketIDs() {
		return PacketID.values();
	}

	@Override
	public IProxyCore getProxy() {
		return Botany.proxy;
	}

	@Override
	public String getChannel() {
		return "BOT";
	}

	@Override
	public String getModId() {
		return Constants.BOTANY_MOD_ID;
	}

	@Override
	protected Class<? extends BinniePacketHandler> getPacketHandler() {
		return PacketHandler.class;
	}

	@Override
	public boolean isAvailable() {
		return BinnieCore.isBotanyActive();
	}

	public static class PacketHandler extends BinniePacketHandler {
		public PacketHandler() {
			super(Botany.instance);
		}
	}
}
