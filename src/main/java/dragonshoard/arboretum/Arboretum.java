package dragonshoard.arboretum;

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
import dragonshoard.arboretum.api.climate.ClimateManager;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.core.ForestryEvent;
import dragonshoard.arboretum.apiculture.VillageCreationApiculture;
import dragonshoard.arboretum.apiculture.gui.ContainerAlveary;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyFrame;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyHatchery;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyMutator;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyStimulator;
import dragonshoard.arboretum.apiculture.gui.ContainerBeeHousing;
import dragonshoard.arboretum.apiculture.gui.GuiAlveary;
import dragonshoard.arboretum.apiculture.gui.GuiAlvearyFrame;
import dragonshoard.arboretum.apiculture.gui.GuiAlvearyHatchery;
import dragonshoard.arboretum.apiculture.gui.GuiAlvearyMutator;
import dragonshoard.arboretum.apiculture.gui.GuiAlvearyStimulator;
import dragonshoard.arboretum.apiculture.gui.GuiBeeHousing;
import dragonshoard.arboretum.arboriculture.WoodAccess;
import dragonshoard.arboretum.botany.Botany;
import dragonshoard.arboretum.core.CreativeTabForestry;
import dragonshoard.arboretum.core.EventHandlerCore;
import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.core.ModuleFluids;
import dragonshoard.arboretum.core.advancements.AdvancementManager;
import dragonshoard.arboretum.core.circuits.ContainerSolderingIron;
import dragonshoard.arboretum.core.circuits.GuiSolderingIron;
import dragonshoard.arboretum.core.climate.ClimateFactory;
import dragonshoard.arboretum.core.climate.ClimateRoot;
import dragonshoard.arboretum.core.climate.ClimateStateHelper;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.config.GameMode;
import dragonshoard.arboretum.core.debug.ModelPathDiagnostics;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.errors.ErrorStateRegistry;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.genetics.alleles.AlleleHelper;
import dragonshoard.arboretum.core.gui.ContainerAlyzer;
import dragonshoard.arboretum.core.gui.ContainerEscritoire;
import dragonshoard.arboretum.core.gui.ContainerNaturalistInventory;
import dragonshoard.arboretum.core.gui.GuiAlyzer;
import dragonshoard.arboretum.core.gui.GuiAnalyzer;
import dragonshoard.arboretum.core.gui.GuiEscritoire;
import dragonshoard.arboretum.core.gui.GuiNaturalistInventory;
import dragonshoard.arboretum.core.gui.minecraft.ContainerCraftGUI;
import dragonshoard.arboretum.core.gui.minecraft.GuiCraftGUI;
import dragonshoard.arboretum.core.gui.minecraft.ModuleCraftGUI;
import dragonshoard.arboretum.core.gui.resource.stylesheet.StyleSheetManager;
import dragonshoard.arboretum.core.items.ModuleItems;
import dragonshoard.arboretum.core.machines.ManagerMachine;
import dragonshoard.arboretum.core.machines.errors.MachineErrorCode;
import dragonshoard.arboretum.core.machines.storage.ContainerCompartment;
import dragonshoard.arboretum.core.machines.storage.GuiCompartment;
import dragonshoard.arboretum.core.machines.storage.ModuleStorage;
import dragonshoard.arboretum.core.models.ModelManager;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.core.multiblock.MultiblockEventHandler;
import dragonshoard.arboretum.core.network.PacketHandler;
import dragonshoard.arboretum.core.proxy.Proxies;
import dragonshoard.arboretum.core.render.ColourProperties;
import dragonshoard.arboretum.core.render.TextureManagerForestry;
import dragonshoard.arboretum.core.utils.FactoryDiagnostics;
import dragonshoard.arboretum.core.worldgen.WorldgenTestHandler;
import dragonshoard.arboretum.cultivation.ModuleCultivation;
import dragonshoard.arboretum.database.gui.ContainerDatabase;
import dragonshoard.arboretum.database.gui.GuiDatabase;
import dragonshoard.arboretum.decor.BlockHedgeRegistration;
import dragonshoard.arboretum.design.Design;
import dragonshoard.arboretum.energy.gui.ContainerEngineBiogas;
import dragonshoard.arboretum.energy.gui.ContainerEnginePeat;
import dragonshoard.arboretum.energy.gui.GuiEngineBiogas;
import dragonshoard.arboretum.energy.gui.GuiEnginePeat;
import dragonshoard.arboretum.factory.gui.ContainerBottler;
import dragonshoard.arboretum.factory.gui.ContainerCarpenter;
import dragonshoard.arboretum.factory.gui.ContainerCentrifuge;
import dragonshoard.arboretum.factory.gui.ContainerFabricator;
import dragonshoard.arboretum.factory.gui.ContainerFermenter;
import dragonshoard.arboretum.factory.gui.ContainerMoistener;
import dragonshoard.arboretum.factory.gui.ContainerRaintank;
import dragonshoard.arboretum.factory.gui.ContainerSqueezer;
import dragonshoard.arboretum.factory.gui.ContainerStill;
import dragonshoard.arboretum.factory.gui.GuiBottler;
import dragonshoard.arboretum.factory.gui.GuiCarpenter;
import dragonshoard.arboretum.factory.gui.GuiCentrifuge;
import dragonshoard.arboretum.factory.gui.GuiFabricator;
import dragonshoard.arboretum.factory.gui.GuiFermenter;
import dragonshoard.arboretum.factory.gui.GuiMoistener;
import dragonshoard.arboretum.factory.gui.GuiRaintank;
import dragonshoard.arboretum.factory.gui.GuiSqueezer;
import dragonshoard.arboretum.factory.gui.GuiStill;
import dragonshoard.arboretum.factory.machines.ErrorCode;
import dragonshoard.arboretum.farming.VillageCreationHopeField;
import dragonshoard.arboretum.farming.gui.GuiFarm;
import dragonshoard.arboretum.food.ModuleFood;
import dragonshoard.arboretum.genetics.Genetics;
import dragonshoard.arboretum.lepidopterology.ModuleLepidopterology;
import dragonshoard.arboretum.lepidopterology.proxy.ProxyLepidopterologyClient;
import dragonshoard.arboretum.modules.ForestryModules;
import dragonshoard.arboretum.modules.InternalModuleHandler;
import dragonshoard.arboretum.modules.ModuleManager;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.EntityRegistration;
import dragonshoard.arboretum.registration.FluidRegistration;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.arboretum.registration.LootFunctionRegistration;
import dragonshoard.arboretum.registration.MachineRegistration;
import dragonshoard.arboretum.registration.MenuRegistry;
import dragonshoard.arboretum.registration.RecipeRegistration;
import dragonshoard.arboretum.registration.VillagerRegistration;
import dragonshoard.arboretum.storage.gui.ContainerBackpack;
import dragonshoard.arboretum.storage.gui.GuiBackpack;
import dragonshoard.arboretum.storage.gui.GuiBackpackT2;
import dragonshoard.arboretum.worktable.ModuleWorktable;
import dragonshoard.arboretum.worktable.gui.ContainerWorktable;
import dragonshoard.arboretum.worktable.gui.GuiWorktable;
import dragonshoard.core.util.Log;


public class Arboretum {

	public static Arboretum instance;

	public static final ManagerMachine MACHINE = new ManagerMachine();
	public static final ManagerGenetics GENETICS = new ManagerGenetics();
	private static final ModuleStorage STORAGE = new ModuleStorage();
	private static final ModuleCraftGUI CRAFT_GUI = new ModuleCraftGUI();
	private static final ModuleItems ITEMS = new ModuleItems();

	@Nullable
	private File configFolder;

	@Nullable
	private static PacketHandler packetHandler;


	public Arboretum(IEventBus modEventBus) {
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

		// Initialize the Arboretum API.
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
		
		// Register Arboretum machine error definitions.
		for (MachineErrorCode errorCode : MachineErrorCode.values()) {
			dragonshoard.arboretum.core.machines.errors.ErrorStateRegistry
	        .registerErrorState(errorCode);
		}
		
		// Register factory machine error definitions.
		for (ErrorCode errorCode : ErrorCode.values()) {
		    dragonshoard.arboretum.core.machines.errors.ErrorStateRegistry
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
				"[Arboretum] Discovered modules: {}",
				ModuleManager.getLoadedModules().stream()
				.map(module -> module.getClass().getName())
				.toList()
				);

		if (!coreLoaded) {
			throw new IllegalStateException(
					"Arboretum module discovery did not load ModuleCore."
					);
		}

		// Initialize module APIs. Core creates the allele registry here.
		ModuleManager.getInternalHandler().runSetup();

		// Register all enabled fluid definitions through Arboretum.
		FluidRegistration.registerDefinitions();

		// Register Arboretum's storage machine before machine registries attach.
		ModuleStorage.registerMachine();

		if (dragonshoard.arboretum.api.genetics.AlleleManager.alleleRegistry == null) {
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

		// Register Arboretum's command handler.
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
				// Initialize Arboretum's rendering resources.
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
				MenuScreens.<dragonshoard.arboretum.core.gui.ContainerAnalyzer, GuiAnalyzer>register(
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
