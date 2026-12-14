package dragonshoard.forestry;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;
import java.io.File;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.gui.screens.MenuScreens;

import dragonshoard.forestry.apiculture.VillageCreationApiculture;
import dragonshoard.forestry.apiculture.gui.ContainerAlveary;
import dragonshoard.forestry.apiculture.gui.ContainerAlvearyFrame;
import dragonshoard.forestry.apiculture.gui.ContainerAlvearyHatchery;
import dragonshoard.forestry.apiculture.gui.ContainerAlvearyMutator;
import dragonshoard.forestry.apiculture.gui.ContainerAlvearyStimulator;
import dragonshoard.forestry.apiculture.gui.GuiAlveary;
import dragonshoard.forestry.apiculture.gui.GuiAlvearyFrame;
import dragonshoard.forestry.apiculture.gui.GuiAlvearyHatchery;
import dragonshoard.forestry.apiculture.gui.GuiAlvearyMutator;
import dragonshoard.forestry.apiculture.gui.GuiAlvearyStimulator;
import dragonshoard.forestry.apiculture.gui.ContainerBeeHousing;
import dragonshoard.forestry.apiculture.gui.GuiBeeHousing;

import dragonshoard.forestry.arboriculture.WoodAccess;

import dragonshoard.forestry.api.climate.ClimateManager;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.core.ForestryEvent;

import dragonshoard.forestry.core.CreativeTabForestry;
import dragonshoard.forestry.core.EventHandlerCore;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.ModuleFluids;
import dragonshoard.forestry.core.advancements.AdvancementManager;
import dragonshoard.forestry.core.circuits.GuiSolderingIron;
import dragonshoard.forestry.core.circuits.ContainerSolderingIron;
import dragonshoard.forestry.core.climate.ClimateFactory;
import dragonshoard.forestry.core.climate.ClimateRoot;
import dragonshoard.forestry.core.climate.ClimateStateHelper;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.config.GameMode;
import dragonshoard.forestry.core.debug.ModelPathDiagnostics;
import dragonshoard.forestry.core.errors.EnumErrorCode;
import dragonshoard.forestry.core.errors.ErrorStateRegistry;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.genetics.alleles.AlleleHelper;
import dragonshoard.forestry.core.gui.ContainerAlyzer;
import dragonshoard.forestry.core.gui.GuiAnalyzer;
import dragonshoard.forestry.core.gui.GuiAlyzer;
import dragonshoard.forestry.core.gui.ContainerEscritoire;
import dragonshoard.forestry.core.gui.GuiEscritoire;
import dragonshoard.forestry.core.gui.ContainerNaturalistInventory;
import dragonshoard.forestry.core.gui.GuiNaturalistInventory;
import dragonshoard.forestry.core.gui.minecraft.ContainerCraftGUI;
import dragonshoard.forestry.core.gui.minecraft.GuiCraftGUI;
import dragonshoard.forestry.core.gui.minecraft.ModuleCraftGUI;
import dragonshoard.forestry.core.gui.resource.stylesheet.StyleSheetManager;
import dragonshoard.forestry.core.multiblock.MultiblockEventHandler;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.storage.ModuleStorage;
import dragonshoard.forestry.core.models.ModelManager;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.network.PacketHandler;
import dragonshoard.forestry.core.proxy.Proxies;
import dragonshoard.forestry.core.render.ColourProperties;
import dragonshoard.forestry.core.render.TextureManagerForestry;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.core.worldgen.WorldgenTestHandler;
import dragonshoard.forestry.core.items.ModuleItems;
import dragonshoard.forestry.core.machines.storage.ContainerCompartment;
import dragonshoard.forestry.core.machines.storage.GuiCompartment;
import dragonshoard.forestry.core.utils.FactoryDiagnostics;

import dragonshoard.forestry.cultivation.ModuleCultivation;

import dragonshoard.forestry.database.gui.ContainerDatabase;
import dragonshoard.forestry.database.gui.GuiDatabase;
import dragonshoard.forestry.decor.BlockHedgeRegistration;
import dragonshoard.forestry.design.Design;

import dragonshoard.forestry.energy.gui.ContainerEnginePeat;
import dragonshoard.forestry.energy.gui.ContainerEngineBiogas;
import dragonshoard.forestry.energy.gui.GuiEnginePeat;
import dragonshoard.forestry.energy.gui.GuiEngineBiogas;

import dragonshoard.forestry.food.ModuleFood;

import dragonshoard.forestry.genetics.Genetics;

import dragonshoard.forestry.lepidopterology.proxy.ProxyLepidopterologyClient;
import dragonshoard.forestry.lepidopterology.ModuleLepidopterology;

import dragonshoard.forestry.modules.ForestryModules;
import dragonshoard.forestry.modules.InternalModuleHandler;
import dragonshoard.forestry.modules.ModuleManager;

import dragonshoard.forestry.registration.BlockEntityRegistration;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.EntityRegistration;
import dragonshoard.forestry.registration.FluidRegistration;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.registration.LootFunctionRegistration;
import dragonshoard.forestry.registration.MachineRegistration;
import dragonshoard.forestry.registration.MenuRegistry;
import dragonshoard.forestry.registration.VillagerRegistration;
import dragonshoard.forestry.farming.VillageCreationHopeField;
import dragonshoard.forestry.farming.gui.GuiFarm;

import dragonshoard.forestry.factory.gui.ContainerBottler;
import dragonshoard.forestry.factory.gui.GuiBottler;
import dragonshoard.forestry.factory.gui.ContainerCarpenter;
import dragonshoard.forestry.factory.gui.GuiCarpenter;
import dragonshoard.forestry.factory.gui.ContainerCentrifuge;
import dragonshoard.forestry.factory.gui.GuiCentrifuge;
import dragonshoard.forestry.factory.gui.ContainerFabricator;
import dragonshoard.forestry.factory.gui.GuiFabricator;
import dragonshoard.forestry.factory.gui.ContainerFermenter;
import dragonshoard.forestry.factory.gui.GuiFermenter;
import dragonshoard.forestry.factory.gui.ContainerMoistener;
import dragonshoard.forestry.factory.gui.GuiMoistener;
import dragonshoard.forestry.factory.gui.ContainerRaintank;
import dragonshoard.forestry.factory.gui.GuiRaintank;
import dragonshoard.forestry.factory.gui.ContainerSqueezer;
import dragonshoard.forestry.factory.gui.GuiSqueezer;
import dragonshoard.forestry.factory.gui.ContainerStill;
import dragonshoard.forestry.factory.gui.GuiStill;
import dragonshoard.forestry.factory.machines.ErrorCode;
import dragonshoard.forestry.registration.RecipeRegistration;

import dragonshoard.forestry.worktable.ModuleWorktable;
import dragonshoard.forestry.worktable.gui.ContainerWorktable;
import dragonshoard.forestry.worktable.gui.GuiWorktable;


import dragonshoard.forestry.storage.gui.ContainerBackpack;
import dragonshoard.forestry.storage.gui.GuiBackpack;
import dragonshoard.forestry.storage.gui.GuiBackpackT2;
import dragonshoard.forestry.botany.Botany;
import dragonshoard.forestry.core.machines.errors.MachineErrorCode;


public class Forestry {

	public static Forestry instance;

	public static final ManagerMachine MACHINE = new ManagerMachine();
	public static final ManagerGenetics GENETICS = new ManagerGenetics();
	private static final ModuleStorage STORAGE = new ModuleStorage();
	private static final ModuleCraftGUI CRAFT_GUI = new ModuleCraftGUI();
	private static final ModuleItems ITEMS = new ModuleItems();

	@Nullable
	private File configFolder;

	@Nullable
	private static PacketHandler packetHandler;


	public Forestry(IEventBus modEventBus) {
		instance = this;


		// Register villagers and entities.
		VillagerRegistration.register(modEventBus);
		EntityRegistration.register(modEventBus);

		// Register items.
		ItemRegistration.register(modEventBus);
		

		// Register block entities.
		BlockEntityRegistration.register(modEventBus);
		
		// Register recipe serializers.
		RecipeRegistration.register(modEventBus);

		// Initialize the Forestry API.
		ForestryAPI.instance = this;
		ForestryAPI.forestryConstants = new Constants();
		ForestryAPI.errorStateRegistry = new ErrorStateRegistry();
		
		// Initialize the design system before modules or blocks use it.
		Design.initialize();


		ClimateManager.climateRoot =
				ForestryAPI.climateManager = ClimateRoot.getInstance();
		ClimateManager.climateFactory = ClimateFactory.INSTANCE;
		ClimateManager.stateHelper = ClimateStateHelper.INSTANCE;

		EnumErrorCode.init();
		
		// Register Forestry machine error definitions.
		for (MachineErrorCode errorCode : MachineErrorCode.values()) {
			dragonshoard.forestry.core.machines.errors.ErrorStateRegistry
	        .registerErrorState(errorCode);
		}
		
		// Register factory machine error definitions.
		for (ErrorCode errorCode : ErrorCode.values()) {
		    dragonshoard.forestry.core.machines.errors.ErrorStateRegistry
		            .registerErrorState(errorCode);
		}

		// Configuration.
		configFolder = FMLPaths.CONFIGDIR.get()
				.resolve(Constants.MOD_ID)
				.toFile();

		Config.registerConfigs();
		GameMode.registerConfigs();
		ModuleLepidopterology.registerConfig();

		// Initialize networking.
		packetHandler = new PacketHandler();

		// Register module containers.
		ModuleManager moduleManager = ModuleManager.getInstance();
		ForestryAPI.moduleManager = moduleManager;

		moduleManager.registerContainers(
				new ForestryModules()//,
				//new ForestryCompatPlugins()
				);
		
		new Botany(modEventBus);
		new Genetics(modEventBus);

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

		// Register all enabled fluid definitions through Forestry.
		FluidRegistration.registerDefinitions();

		// Register Forestry's storage machine before machine registries attach.
		ModuleStorage.registerMachine();

		if (dragonshoard.forestry.api.genetics.AlleleManager.alleleRegistry == null) {
			throw new IllegalStateException(
					"ModuleCore setup did not initialize AlleleManager.alleleRegistry."
					);
		}
		
		// Register blocks after the genetics API has been initialized.
		BlockRegistration.register(modEventBus);
		BlockHedgeRegistration.register(modEventBus);

		// Only register blocks after module APIs are initialized.

		if (FMLEnvironment.dist == Dist.CLIENT) {
			modEventBus.addListener(ColourProperties::registerReloadListener);
			modEventBus.addListener(this::registerStyleSheetReloadListener);
			ProxyLepidopterologyClient.registerRenderers(modEventBus);
		}


		MinecraftForge.EVENT_BUS.post(
				new ForestryEvent.PreInit(this, null)
				);
		
		

		// Register the remaining deferred registries.
		MenuRegistry.register(modEventBus);
		FluidRegistration.register(modEventBus);
		LootFunctionRegistration.register(modEventBus);
		
		// Register machine blocks and items.
		MachineRegistration.register(modEventBus);

		CreativeTabForestry.register(modEventBus);

		// Register common event handlers.
		MinecraftForge.EVENT_BUS.register(new EventHandlerCore());
		MinecraftForge.EVENT_BUS.register(new MultiblockEventHandler());
		MinecraftForge.EVENT_BUS.register(new VillageCreationApiculture());
		MinecraftForge.EVENT_BUS.register(new VillageCreationHopeField());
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

	private void registerStyleSheetReloadListener(RegisterClientReloadListenersEvent event) {
		event.registerReloadListener(new StyleSheetManager());
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			ModuleCore.initializeRegistries();
			ModuleFluids.initializeRegistries();
			ModuleFood.initializeRegistries();
			ModuleCultivation.initializeRegistries();
			ModuleWorktable.initializeRegistries();

			WoodAccess.getInstance().registerForestryBlocks();

			// Initialize the active game mode before module pre-initialization.
			String gameMode = Config.gameMode;
			Preconditions.checkNotNull(gameMode);

			ForestryAPI.activeMode = new GameMode(gameMode);

			InternalModuleHandler handler =
					ModuleManager.getInternalHandler();

			handler.runPreInit(FMLEnvironment.dist);
			STORAGE.preInit();
			CRAFT_GUI.preInit();

			for (ForestryManagerBase manager : ForestryManagerBase.getManagers()) {
			    manager.preInit();
			}

			ItemRegistration.BEE_COMBS.get().registerResearchSuitability();
			
			STORAGE.init();
			CRAFT_GUI.init();

			for (ForestryManagerBase manager : ForestryManagerBase.getManagers()) {
			    manager.init();
			}
			
			// Run module initialization and recipe registration.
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
			
			ModelPathDiagnostics.start();
			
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
				MenuScreens.<ContainerCraftGUI, GuiCraftGUI>register(
				        MenuRegistry.GENESIS.get(),
				        (menu, inventory, title) -> menu.getWindow().getGui()
				);
				MenuScreens.<ContainerCraftGUI, GuiCraftGUI>register(
				        MenuRegistry.ARBORIST_DATABASE.get(),
				        (menu, inventory, title) -> menu.getWindow().getGui()
				);
				MenuScreens.<ContainerCraftGUI, GuiCraftGUI>register(
				        MenuRegistry.GENETICS_DATABASE.get(),
				        (menu, inventory, title) -> menu.getWindow().getGui()
				);
				MenuScreens.<ContainerCraftGUI, GuiCraftGUI>register(
				        MenuRegistry.BOTANY_DATABASE.get(),
				        (menu, inventory, title) -> menu.getWindow().getGui()
				);
				MenuScreens.<ContainerCraftGUI, GuiCraftGUI>register(
				        MenuRegistry.APIARIST_DATABASE.get(),
				        (menu, inventory, title) -> menu.getWindow().getGui()
				);
				MenuScreens.<ContainerCraftGUI, GuiCraftGUI>register(
				        MenuRegistry.LEPIDOPTERIST_DATABASE.get(),
				        (menu, inventory, title) -> menu.getWindow().getGui()
				);
				MenuScreens.<ContainerCraftGUI, GuiCraftGUI>register(
				        MenuRegistry.FACTORY_MACHINE.get(),
				        (menu, inventory, title) -> menu.getWindow().getGui()
				);
				MenuScreens.<ContainerCraftGUI, GuiCraftGUI>register(
				        MenuRegistry.BOTANY_MACHINE.get(),
				        (menu, inventory, title) -> menu.getWindow().getGui()
				);
				MenuScreens.<ContainerCraftGUI, GuiCraftGUI>register(
				        MenuRegistry.GENETICS_MACHINE.get(),
				        (menu, inventory, title) -> menu.getWindow().getGui()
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
				MenuScreens.<ContainerCraftGUI, GuiCraftGUI>register(
				        MenuRegistry.FIELD_KIT.get(),
				        (menu, inventory, title) -> menu.getWindow().getGui()
				);
				ItemBlockRenderTypes.setRenderLayer(
						BlockRegistration.BEE_COMBS_0.get(),
						RenderType.cutout()
						);
				ItemBlockRenderTypes.setRenderLayer(
						BlockRegistration.BEE_COMBS_1.get(),
						RenderType.cutout()
						);
				// Botany stained glass uses the translucent render layer.
				ItemBlockRenderTypes.setRenderLayer(
						BlockRegistration.BOTANY_STAINED_GLASS.get(),
						RenderType.translucent()
						);
				ItemBlockRenderTypes.setRenderLayer(
				        BlockHedgeRegistration.HEDGE.get(),
				        RenderType.cutout()
				);
				// Initialize Forestry's rendering resources.
				Proxies.common.initRendering();
				Proxies.common.registerModels();
				MenuScreens.register(MenuRegistry.FARM.get(), GuiFarm::new);
				MenuScreens.<ContainerAlveary, GuiAlveary>register(
						MenuRegistry.ALVEARY.get(),
						GuiAlveary::new
						);
				MenuScreens.<ContainerAlvearyStimulator, GuiAlvearyStimulator>register(
				        MenuRegistry.ALVEARY_STIMULATOR.get(),
				        (menu, inventory, title) -> new GuiAlvearyStimulator(
				                inventory,
				                menu.getTile(),
				                menu
				        )
				);
				MenuScreens.<ContainerAlvearyFrame, GuiAlvearyFrame>register(
				        MenuRegistry.ALVEARY_FRAME.get(),
				        (menu, inventory, title) -> new GuiAlvearyFrame(
				                inventory,
				                menu.getTile(),
				                menu
				        )
				);

				MenuScreens.<ContainerAlvearyHatchery, GuiAlvearyHatchery>register(
				        MenuRegistry.ALVEARY_HATCHERY.get(),
				        (menu, inventory, title) -> new GuiAlvearyHatchery(
				                inventory,
				                menu.getTile(),
				                menu
				        )
				);

				MenuScreens.<ContainerAlvearyMutator, GuiAlvearyMutator>register(
				        MenuRegistry.ALVEARY_MUTATOR.get(),
				        (menu, inventory, title) -> new GuiAlvearyMutator(
				                inventory,
				                menu.getTile(),
				                menu
				        )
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
				MenuScreens.<dragonshoard.forestry.core.gui.ContainerAnalyzer, GuiAnalyzer>register(
						MenuRegistry.ANALYZER.get(),
						(menu, inventory, title) -> new GuiAnalyzer(menu, inventory, title)
						);
				MenuScreens.<ContainerDatabase, GuiDatabase>register(
						MenuRegistry.DATABASE.get(),
						GuiDatabase::new
						);
				MenuScreens.<ContainerAlyzer, GuiAlyzer>register(
						MenuRegistry.PORTABLE_ANALYZER.get(),
						GuiAlyzer::new
						);
				MenuScreens.<ContainerSolderingIron, GuiSolderingIron>register(
						MenuRegistry.SOLDERING_IRON.get(),
						GuiSolderingIron::new
						);
				MenuScreens.<ContainerCompartment, GuiCompartment>register(
				        MenuRegistry.COMPARTMENT.get(),
				        GuiCompartment::new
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
	    // Ensure all built-in allele families are registered before genetics
	    // managers collect the alleles required by their breeding systems.
	    AlleleHelper.getInstance();

	    ModuleManager.getInternalHandler().runPostInit();
	    ITEMS.postInit();
	    STORAGE.postInit();
	    CRAFT_GUI.postInit();

	    for (ForestryManagerBase manager : ForestryManagerBase.getManagers()) {
	        manager.postInit();
	    }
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
