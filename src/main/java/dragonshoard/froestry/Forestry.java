package forestry;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;
import java.io.File;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;

import forestry.api.climate.ClimateManager;
import forestry.api.core.ForestryAPI;
import forestry.api.core.ForestryEvent;
import forestry.core.CreativeTabForestry;
import forestry.core.EventHandlerCore;
import forestry.core.ModuleCore;
import forestry.core.ModuleFluids;
import forestry.core.advancements.AdvancementManager;
import forestry.core.climate.ClimateFactory;
import forestry.core.climate.ClimateRoot;
import forestry.core.climate.ClimateStateHelper;
import forestry.core.config.Config;
import forestry.core.config.Constants;
import forestry.core.config.GameMode;
import forestry.core.errors.EnumErrorCode;
import forestry.core.errors.ErrorStateRegistry;
import forestry.core.multiblock.MultiblockEventHandler;
import forestry.core.worldgen.WorldgenTestHandler;
import forestry.core.network.PacketHandler;
import forestry.core.proxy.Proxies;
import forestry.core.render.ColourProperties;
import forestry.core.utils.Log;
import forestry.cultivation.ModuleCultivation;
import forestry.food.ModuleFood;
import forestry.greenhouse.ModuleGreenhouse;
import forestry.lepidopterology.proxy.ProxyLepidopterologyClient;
import forestry.modules.ForestryModules;
import forestry.modules.InternalModuleHandler;
import forestry.modules.ModuleManager;
//import forestry.plugins.ForestryCompatPlugins;
import forestry.registration.BlockEntityRegistration;
import forestry.registration.BlockRegistration;
import forestry.registration.EntityRegistration;
import forestry.registration.FluidRegistration;
import forestry.registration.ItemRegistration;
import forestry.registration.LootFunctionRegistration;
import forestry.registration.MenuRegistry;
import forestry.farming.gui.GuiFarm;
import forestry.factory.gui.ContainerBottler;
import forestry.factory.gui.GuiBottler;
import forestry.factory.gui.ContainerCarpenter;
import forestry.factory.gui.GuiCarpenter;
import forestry.factory.gui.ContainerCentrifuge;
import forestry.factory.gui.GuiCentrifuge;
import forestry.factory.gui.ContainerFabricator;
import forestry.factory.gui.GuiFabricator;
import forestry.factory.gui.ContainerFermenter;
import forestry.factory.gui.GuiFermenter;
import forestry.factory.gui.ContainerMoistener;
import forestry.factory.gui.GuiMoistener;
import forestry.factory.gui.ContainerRaintank;
import forestry.factory.gui.GuiRaintank;
import forestry.factory.gui.ContainerSqueezer;
import forestry.factory.gui.GuiSqueezer;
import forestry.factory.gui.ContainerStill;
import forestry.factory.gui.GuiStill;
import forestry.apiculture.gui.ContainerAlveary;
import forestry.apiculture.gui.GuiAlveary;
import forestry.apiculture.gui.ContainerBeeHousing;
import forestry.apiculture.gui.GuiBeeHousing;
import forestry.core.gui.GuiAnalyzer;
import forestry.core.gui.GuiAlyzer;
import forestry.core.circuits.GuiSolderingIron;
import forestry.core.circuits.ContainerSolderingIron;
import forestry.core.gui.ContainerAlyzer;
import forestry.energy.gui.ContainerEnginePeat;
import forestry.energy.gui.ContainerEngineBiogas;
import forestry.energy.gui.GuiEnginePeat;
import forestry.energy.gui.GuiEngineBiogas;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import forestry.worktable.ModuleWorktable;
import forestry.worktable.gui.ContainerWorktable;
import forestry.worktable.gui.GuiWorktable;
import forestry.core.gui.ContainerEscritoire;
import forestry.core.gui.GuiEscritoire;
import forestry.core.gui.ContainerNaturalistInventory;
import forestry.core.gui.GuiNaturalistInventory;
import forestry.core.utils.FactoryDiagnostics;
import forestry.storage.gui.ContainerBackpack;
import forestry.storage.gui.GuiBackpack;
import forestry.storage.gui.GuiBackpackT2;

@Mod(Constants.MOD_ID)
public class Forestry {

	public static Forestry instance;

	@Nullable
	private File configFolder;

	@Nullable
	private static PacketHandler packetHandler;

	public Forestry() {
		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		instance = this;

		// Initialize the Forestry API.
		ForestryAPI.instance = this;
		ForestryAPI.forestryConstants = new Constants();
		ForestryAPI.errorStateRegistry = new ErrorStateRegistry();

		ClimateManager.climateRoot =
				ForestryAPI.climateManager = ClimateRoot.getInstance();
		ClimateManager.climateFactory = ClimateFactory.INSTANCE;
		ClimateManager.stateHelper = ClimateStateHelper.INSTANCE;

		EnumErrorCode.init();

		// Configuration.
		configFolder = FMLPaths.CONFIGDIR.get()
		        .resolve(Constants.MOD_ID)
		        .toFile();

		Config.registerConfigs();
		GameMode.registerConfigs();

		// Initialize networking.
		packetHandler = new PacketHandler();

		// Register module containers.
		ModuleManager moduleManager = ModuleManager.getInstance();
		ForestryAPI.moduleManager = moduleManager;

		moduleManager.registerContainers(
				new ForestryModules()//,
				//new ForestryCompatPlugins()
				);

		/*
		 * Module setup must happen during construction, before Forge fires
		 * the deferred registry events. Modules register their deferred
		 * items, blocks, and other objects during this stage.
		 */

		/*
		 * Initialize module APIs first. Core setup creates the allele
		 * registry, which is required when tree classifications load.
		 */

		ModuleManager.runSetup();

		// Verify that module discovery actually found Core.
		boolean coreLoaded = ModuleManager.getLoadedModules().stream()
				.anyMatch(ModuleCore.class::isInstance);

		Log.info(
				"[Forestry] Discovered modules: {}",
				ModuleManager.getLoadedModules().stream()
				.map(module -> module.getClass().getName())
				.toList()
				);

		if (!coreLoaded) {
			throw new IllegalStateException(
					"Forestry module discovery did not load ModuleCore."
					);
		}

		// Initialize module APIs. Core creates the allele registry here.
		ModuleManager.getInternalHandler().runSetup();

		if (forestry.api.genetics.AlleleManager.alleleRegistry == null) {
			throw new IllegalStateException(
					"ModuleCore setup did not initialize AlleleManager.alleleRegistry."
					);
		}

		// Only register blocks after module APIs are initialized.
		BlockRegistration.register(modEventBus);
		EntityRegistration.register(modEventBus);

		if (FMLEnvironment.dist == Dist.CLIENT) {
			modEventBus.addListener(ColourProperties::registerReloadListener);
			ProxyLepidopterologyClient.registerRenderers(modEventBus);
		}


		MinecraftForge.EVENT_BUS.post(
				new ForestryEvent.PreInit(this, null)
				);

		// Register the remaining deferred registries.
		ItemRegistration.register(modEventBus);

		BlockEntityRegistration.register(modEventBus);
		MenuRegistry.register(modEventBus);
		FluidRegistration.register(modEventBus);

		LootFunctionRegistration.register(modEventBus);
		
		CreativeTabForestry.register(modEventBus);

		// Register common event handlers.
		MinecraftForge.EVENT_BUS.register(new EventHandlerCore());
		MinecraftForge.EVENT_BUS.register(new MultiblockEventHandler());
		MinecraftForge.EVENT_BUS.register(new WorldgenTestHandler());

		Proxies.common.registerEventHandlers();

		// Lifecycle events.
		modEventBus.addListener(this::commonSetup);
		modEventBus.addListener(this::clientSetup);
		modEventBus.addListener(this::loadComplete);

		// Register Forestry's command handler.
		MinecraftForge.EVENT_BUS.register(this);
	}



	public static PacketHandler getPacketHandler() {
		return Preconditions.checkNotNull(packetHandler);
	}

	/**
	 * Common setup replaces the old pre-initialization and initialization
	 * stages.
	 */

private void commonSetup(FMLCommonSetupEvent event) {
    event.enqueueWork(() -> {
        ModuleCore.initializeRegistries();
        ModuleFluids.initializeRegistries();
        ModuleFood.initializeRegistries();
        ModuleCultivation.initializeRegistries();
        ModuleGreenhouse.initializeRegistries();
        ModuleWorktable.initializeRegistries();

        forestry.arboriculture.WoodAccess.getInstance()
                .registerForestryBlocks();

        // Initialize the active game mode before module pre-initialization.
        String gameMode = Config.gameMode;
        Preconditions.checkNotNull(gameMode);

        ForestryAPI.activeMode = new GameMode(gameMode);

        InternalModuleHandler handler =
                ModuleManager.getInternalHandler();

        handler.runPreInit(FMLEnvironment.dist);
        handler.runInit();

        AdvancementManager.registerTriggers();

        Proxies.common.registerTickHandlers();
    });
}


	/**
	 * Client-only initialization.
	 */
	private void clientSetup(FMLClientSetupEvent event) {
		if (FMLEnvironment.dist == Dist.CLIENT) {
			event.enqueueWork(() -> {
				MenuScreens.<ContainerWorktable, GuiWorktable>register(
                        MenuRegistry.WORKTABLE.get(),
                        GuiWorktable::new
                );
                MenuScreens.<ContainerEscritoire, GuiEscritoire>register(
                        MenuRegistry.ESCRITOIRE.get(),
                        GuiEscritoire::new
                );
                MenuScreens.<ContainerBottler, GuiBottler>register(
                        MenuRegistry.BOTTLER.get(),
                        GuiBottler::new
                );
                MenuScreens.<ContainerCarpenter, GuiCarpenter>register(
                        MenuRegistry.CARPENTER.get(),
                        GuiCarpenter::new
                );
                MenuScreens.<ContainerCentrifuge, GuiCentrifuge>register(
                        MenuRegistry.CENTRIFUGE.get(),
                        GuiCentrifuge::new
                );
                MenuScreens.<ContainerFabricator, GuiFabricator>register(
                        MenuRegistry.FABRICATOR.get(),
                        GuiFabricator::new
                );
                MenuScreens.<ContainerFermenter, GuiFermenter>register(
                        MenuRegistry.FERMENTER.get(),
                        GuiFermenter::new
                );
                MenuScreens.<ContainerMoistener, GuiMoistener>register(
                        MenuRegistry.MOISTENER.get(),
                        GuiMoistener::new
                );
                MenuScreens.<ContainerRaintank, GuiRaintank>register(
                        MenuRegistry.RAINTANK.get(),
                        GuiRaintank::new
                );
                MenuScreens.<ContainerSqueezer, GuiSqueezer>register(
                        MenuRegistry.SQUEEZER.get(),
                        GuiSqueezer::new
                );
                MenuScreens.<ContainerStill, GuiStill>register(
                        MenuRegistry.STILL.get(),
                        GuiStill::new
                );
                ItemBlockRenderTypes.setRenderLayer(
                        BlockRegistration.BEE_COMBS_0.get(),
                        RenderType.cutout()
                );
                ItemBlockRenderTypes.setRenderLayer(
                        BlockRegistration.BEE_COMBS_1.get(),
                        RenderType.cutout()
                );
                Proxies.render.initRendering();
				Proxies.render.registerModels();
				MenuScreens.register(MenuRegistry.FARM.get(), GuiFarm::new);
				MenuScreens.<ContainerAlveary, GuiAlveary>register(
						MenuRegistry.ALVEARY.get(),
						GuiAlveary::new
				);
                MenuScreens.<ContainerBeeHousing, GuiBeeHousing<ContainerBeeHousing>>register(
                        MenuRegistry.APIARY.get(),
                        (menu, inventory, title) -> new GuiBeeHousing<>(
                                menu.getTile(), menu, inventory, title,
                                GuiBeeHousing.Icon.APIARY
                        )
                );
                MenuScreens.<ContainerBeeHousing, GuiBeeHousing<ContainerBeeHousing>>register(
                        MenuRegistry.BEE_HOUSE.get(),
                        (menu, inventory, title) -> new GuiBeeHousing<>(
                                menu.getTile(), menu, inventory, title,
                                GuiBeeHousing.Icon.BEE_HOUSE
                        )
                );
				MenuScreens.<ContainerEnginePeat, GuiEnginePeat>register(
						MenuRegistry.PEAT_ENGINE.get(),
						(menu, inventory, title) -> new GuiEnginePeat(menu, inventory, title)
				);
				MenuScreens.<ContainerEngineBiogas, GuiEngineBiogas>register(
						MenuRegistry.BIOGAS_ENGINE.get(),
						(menu, inventory, title) -> new GuiEngineBiogas(menu, inventory, title)
				);
				MenuScreens.<forestry.core.gui.ContainerAnalyzer, GuiAnalyzer>register(
						MenuRegistry.ANALYZER.get(),
						(menu, inventory, title) -> new GuiAnalyzer(menu, inventory, title)
				);
				MenuScreens.<ContainerAlyzer, GuiAlyzer>register(
						MenuRegistry.PORTABLE_ANALYZER.get(),
						GuiAlyzer::new
				);
				MenuScreens.<ContainerSolderingIron, GuiSolderingIron>register(
						MenuRegistry.SOLDERING_IRON.get(),
						GuiSolderingIron::new
				);

				MenuScreens.<ContainerNaturalistInventory, GuiNaturalistInventory<ContainerNaturalistInventory>>register(
                        MenuRegistry.NATURALIST_CHEST.get(),
                        (menu, inventory, title) -> {
                            FactoryDiagnostics.log(
                                    "Naturalist chest screen factory: tile="
                                            + menu.getTile().getClass().getName()
                                            + ", speciesRoot="
                                            + (menu.getTile().getSpeciesRoot() == null
                                                    ? "null"
                                                    : menu.getTile().getSpeciesRoot().getClass().getName())
                                            + ", page=" + menu.getSelectedPage()
                            );
                            try {
                                GuiNaturalistInventory<ContainerNaturalistInventory> screen =
                                        new GuiNaturalistInventory<>(
                                                menu.getTile().getSpeciesRoot(),
                                                inventory.player,
                                                menu,
                                                menu.getSelectedPage(),
                                                5
                                        );
                                FactoryDiagnostics.log(
                                        "Naturalist chest screen created: "
                                                + screen.getClass().getName()
                                );
                                return screen;
                            } catch (RuntimeException | Error exception) {
                                FactoryDiagnostics.log(
                                        "Naturalist chest screen creation failed: "
                                                + exception.getClass().getName()
                                                + ": " + exception.getMessage()
                                );
                                throw exception;
                            }
                        }
                );
                MenuScreens.<ContainerBackpack, GuiBackpack>register(
						MenuRegistry.BACKPACK.get(),
						(menu, inventory, title) ->
								menu.getItemInventory().getContainerSize() > 15
										? new GuiBackpackT2(menu, inventory, title)
										: new GuiBackpack(menu, inventory, title)
				);
			});
		}
	}

	/**
	 * Runs after the other mod initialization stages have completed.
	 */
	private void loadComplete(FMLLoadCompleteEvent event) {
		ModuleManager.getInternalHandler().runPostInit();
	}

	@SubscribeEvent
	public void registerCommands(RegisterCommandsEvent event) {
		ModuleManager.registerCommands(event);
	}

	@Nullable
	public File getConfigFolder() {
		return configFolder;
	}
}
