package dragonshoard.arboretum.core.proxy;

import java.io.File;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.hives.IHiveRegistry.HiveType;
import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.apiculture.blocks.BlockHoneyComb;
import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;
import dragonshoard.arboretum.arboriculture.genetics.TreeGenome;
import dragonshoard.arboretum.botany.genetics.EnumFlowerType;
import dragonshoard.arboretum.botany.items.BotanyItems;
import dragonshoard.arboretum.core.ClimateHandlerClient;
import dragonshoard.arboretum.core.TickHandlerCoreClient;
import dragonshoard.arboretum.core.blocks.MachinePropertiesTesr;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.fluids.FluidType;
import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.core.items.EnumContainerType;
import dragonshoard.arboretum.core.items.FluidHandlerItemForestry;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.arboretum.core.machines.render.RenderTESRMachine;
import dragonshoard.arboretum.core.models.ModelManager;
import dragonshoard.arboretum.core.multiblock.MultiblockClientTickHandler;
import dragonshoard.arboretum.core.multiblock.MultiblockEventHandlerClient;
import dragonshoard.arboretum.core.render.ForestryResourceManager;
import dragonshoard.arboretum.core.render.RenderAnalyzer;
import dragonshoard.arboretum.core.render.RenderEscritoire;
import dragonshoard.arboretum.core.render.RenderMachine;
import dragonshoard.arboretum.core.render.RenderMill;
import dragonshoard.arboretum.core.render.RenderNaturalistChest;
import dragonshoard.arboretum.core.render.TextureManagerForestry;
import dragonshoard.arboretum.core.tiles.TileAnalyzer;
import dragonshoard.arboretum.core.tiles.TileBase;
import dragonshoard.arboretum.core.tiles.TileEscritoire;
import dragonshoard.arboretum.core.tiles.TileForestry;
import dragonshoard.arboretum.core.tiles.TileMill;
import dragonshoard.arboretum.core.tiles.TileNaturalistChest;
import dragonshoard.arboretum.core.utils.FactoryDiagnostics;
import dragonshoard.arboretum.decor.BlockHedge;
import dragonshoard.arboretum.decor.BlockHedgeRegistration;
import dragonshoard.arboretum.factory.ModuleFactory;
import dragonshoard.arboretum.food.items.ItemDrink;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.FluidRegistration;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.arboretum.registration.MachineRegistration;
import dragonshoard.arboretum.storage.items.ItemBackpack;
import dragonshoard.core.client.render.IColoredBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@SuppressWarnings("unused")
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(
		modid = Constants.MOD_ID,
		bus = Mod.EventBusSubscriber.Bus.MOD,
		value = Dist.CLIENT
		)
public class ProxyClient extends ProxyCommon {

	private static Minecraft getMinecraft() {
		return Minecraft.getInstance();
	}

	private static ItemModelShaper getItemModelShaper() {
		return getMinecraft()
				.getItemRenderer()
				.getItemModelShaper();
	}

	// ---------------------------------------------------------------------
	// General client setup
	// ---------------------------------------------------------------------

	@Override
	public void registerTickHandlers() {
		super.registerTickHandlers();

		MinecraftForge.EVENT_BUS.register(new TickHandlerCoreClient());
		MinecraftForge.EVENT_BUS.register(new MultiblockClientTickHandler());
	}

	@Override
	public void registerEventHandlers() {
		MinecraftForge.EVENT_BUS.register(new MultiblockEventHandlerClient());
		MinecraftForge.EVENT_BUS.register(new ClimateHandlerClient());
	}

	@Override
	public Block registerBlock(Block block) {
		ModelManager.getInstance().registerBlockClient(block);
		TextureManagerForestry.getInstance().registerBlock(block);

		

		return super.registerBlock(block);
	}

	@Override
	public Item registerItem(Item item) {
		ModelManager.getInstance().registerItemClient(item);
		TextureManagerForestry.getInstance().registerItem(item);

		

		if (item instanceof ItemBackpack) {
			net.minecraft.client.renderer.item.ItemProperties.register(
					item,
					new ResourceLocation(Constants.ASSETS, "backpack_mode"),
					(stack, level, entity, seed) ->
					ItemBackpack.getMode(stack).ordinal()
					);
		}



		return super.registerItem(item);
	}

	@Override
	public File getForestryRoot() {
		return getMinecraft().gameDirectory;
	}

	@Override
	public double getBlockReachDistance(Player player) {
		Minecraft minecraft = getMinecraft();

		if (player instanceof LocalPlayer && minecraft.gameMode != null) {
			return minecraft.gameMode.getPickRange();
		}

		return 4.0D;
	}

	// ---------------------------------------------------------------------
	// Rendering setup
	// ---------------------------------------------------------------------

	@Override
	public boolean fancyGraphicsEnabled() {
		return getMinecraft().options.graphicsMode().get().getId() > 0;
	}


	@Override
	public void initRendering() {
		/*
		 * Blocks are registered through Forge DeferredRegister, which bypasses
		 * ProxyClient.registerBlock(). Populate the client model and texture
		 * registries explicitly before sprite registration and model setup.
		 */
		for (var blockEntry : BlockRegistration.BLOCKS.getEntries()) {
			Block block = blockEntry.get();
			ModelManager.getInstance().registerBlockClient(block);
			TextureManagerForestry.getInstance().registerBlock(block);
		}
		/*
		 * Forward registered Forestry resource sprites
		 * to the texture manager before atlas stitching.
		 */
		ForestryResourceManager.getInstance().registerSprites();

		/*
		 * Initialize Forestry's default GUI sprites.
		 */
		TextureManagerForestry.initDefaultSprites();
		TextureManagerForestry.getInstance().registerSprites();

		// Forestry saplings and Botany flowers use crossed planes
		// with transparent pixels and must render in the cutout layer.
		ItemBlockRenderTypes.setRenderLayer(
				BlockRegistration.SAPLING_GE.get(),
				RenderType.cutout()
				);
		ItemBlockRenderTypes.setRenderLayer(
				BlockRegistration.BOTANY_FLOWER.get(),
				RenderType.cutout()
				);
	}


	@Override
	public void setRenderDefaultMachine(
			MachinePropertiesTesr<? extends TileBase> machineProperties,
			String gfxBase
			) {
		setRenderer(
				machineProperties,
				context -> new RenderMachine(context, gfxBase)
				);
	}

	@Override
	public void setRenderMill(
			MachinePropertiesTesr<? extends TileMill> machineProperties,
			String gfxBase
			) {
		setRenderer(
				machineProperties,
				context -> new RenderMill(context, gfxBase)
				);
	}

	@Override
	public void setRenderMill(
			MachinePropertiesTesr<? extends TileMill> machineProperties,
			String gfxBase,
			byte charges
			) {
		setRenderer(
				machineProperties,
				context -> new RenderMill(context, gfxBase, charges)
				);
	}

	@Override
	public void setRenderEscritoire(
			MachinePropertiesTesr<? extends TileEscritoire> machineProperties
			) {
		setRenderer(machineProperties, RenderEscritoire::new);
	}

	@Override
	public void setRendererAnalyzer(
			MachinePropertiesTesr<? extends TileAnalyzer> machineProperties
			) {
		setRenderer(
				machineProperties,
				context -> new RenderAnalyzer(
						context,
						"textures/block/analyzer_"
						)
				);
	}

	@Override
	public void setRenderChest(
			MachinePropertiesTesr<? extends TileNaturalistChest> machineProperties,
			String textureName
			) {
		setRenderer(
				machineProperties,
				context -> new RenderNaturalistChest(context, textureName)
				);
	}

	// ---------------------------------------------------------------------
	// Model registration
	// ---------------------------------------------------------------------

	@Override
	public void registerModels() {
	    super.registerModels();

	    registerDefaultForestryItemModels();

	   
	    ModelManager.getInstance().registerModels();

        // Factory and apiculture misc items store their variant in damage.
        // Register one shared predicate so each stack selects its own model.
        ItemProperties.register(
                ItemRegistration.FACTORY_MISC.get(),
                new ResourceLocation(Constants.ASSETS, "misc_variant"),
                (stack, level, entity, seed) -> stack.getDamageValue()
        );

        ItemProperties.register(
                ItemRegistration.BEE_MISC.get(),
                new ResourceLocation(Constants.ASSETS, "misc_variant"),
                (stack, level, entity, seed) -> stack.getDamageValue()
        );

        // Genetics materials are metadata variants of the shared misc item.
        ItemProperties.register(
                dragonshoard.arboretum.genetics.modules.ModuleCore.itemGenetics,
                new ResourceLocation(Constants.ASSETS, "genetics_variant"),
                (stack, level, entity, seed) -> stack.getDamageValue()
        );

        // Select the master butterfly database model from its metadata.
        ItemProperties.register(
                ItemRegistration.LEPIDOPTERIST_DATABASE.get(),
                new ResourceLocation(Constants.ASSETS, "database_master"),
                (stack, level, entity, seed) ->
                        dragonshoard.arboretum.core.blocks.TileEntityMetadata
                                .getItemDamage(stack) > 0 ? 1.0F : 0.0F
        );

		// Select the correct glass model from the glassware type stored in stack NBT.
		ItemProperties.register(
				ItemRegistration.DRINK.get(),
				new ResourceLocation(Constants.ASSETS, "glassware"),
				(stack, level, entity, seed) ->
					((ItemDrink) ItemRegistration.DRINK.get())
						.getGlassware(stack).ordinal()
				);


		// Deferred-registered resource storage block items.
		ModelManager.getInstance().registerItemModel(
				BlockRegistration.RESOURCE_STORAGE_APATITE.get().asItem(),
				0,
				"resource_storage_apatite"
				);
		ModelManager.getInstance().registerItemModel(
				BlockRegistration.RESOURCE_STORAGE_COPPER.get().asItem(),
				0,
				"resource_storage_copper"
				);
		ModelManager.getInstance().registerItemModel(
				BlockRegistration.RESOURCE_STORAGE_TIN.get().asItem(),
				0,
				"resource_storage_tin"
				);
		ModelManager.getInstance().registerItemModel(
				BlockRegistration.RESOURCE_STORAGE_BRONZE.get().asItem(),
				0,
				"resource_storage_bronze"
				);

		// Food items and core machine block items.
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.HONEYED_SLICE.get(), 0
				);
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.AMBROSIA.get(), 0
				);
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.HONEY_POT.get(), 0
				);
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.PORTABLE_ALYZER.get(), 0
				);

		ModelManager.getInstance().registerItemModel(
				BlockRegistration.ANALYZER.get().asItem(), 0
				);


		// Bee genetics items.
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.BEE_QUEEN_GE.get(), 0
				);
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.BEE_DRONE_GE.get(), 0
				);
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.BEE_PRINCESS_GE.get(), 0
				);
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.BEE_LARVAE_GE.get(), 0
				);

		// Butterfly genetics items.
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.BUTTERFLY_GE.get(), 0
				);
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.SERUM_GE.get(), 0
				);
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.CATERPILLAR_GE.get(), 0
				);
		ModelManager.getInstance().registerItemModel(
				ItemRegistration.COCOON_GE.get(), 0
				);

		// Fluid containers.
		Item fluidCan = ItemRegistration.CAN.get();
		Item waxCapsule = ItemRegistration.CAPSULE.get();
		Item refractoryCapsule = ItemRegistration.REFRACTORY.get();

		ModelManager.getInstance().registerItemModel(
				fluidCan, 0, "liquids/can_empty"
				);
		ModelManager.getInstance().registerItemModel(
				waxCapsule, 0, "liquids/capsule_empty"
				);
		ModelManager.getInstance().registerItemModel(
				refractoryCapsule, 0, "liquids/refractory_empty"
				);

		// Factory machine inventory models.
		Item factoryMachine = ModuleFactory.blockMachine.asItem();

		ModelManager.getInstance().registerItemModel(
				factoryMachine,
				0,
				Constants.ASSETS,
				"machine"
				);

		ItemProperties.register(
				factoryMachine,
				new ResourceLocation(Constants.ASSETS, "machine_type"),
				(stack, level, entity, seed) ->
				stack.getOrCreateTag().getInt("machine_type")
				);

        // Genetics machine groups use separate registered items and the same
        // machine_type override predicate as Forestry factory machines.
        for (String machineItemName : new String[] {
                "genetics_machine",
                "genetics_adv_machine",
                "genetics_lab_machine"
        }) {
            Item geneticsMachine = ForgeRegistries.ITEMS.getValue(
                    new ResourceLocation(Constants.ASSETS, machineItemName)
            );

            if (geneticsMachine != null) {
                ItemProperties.register(
                        geneticsMachine,
                        new ResourceLocation(Constants.ASSETS, "machine_type"),
                        (stack, level, entity, seed) -> {
                            return dragonshoard.arboretum.core.machines.ItemMachine
                                    .getMachineType(stack);
                        }
                );
            }
        }

		ItemProperties.register(
				fluidCan,
				new ResourceLocation(Constants.ASSETS, "filled"),
				(stack, level, entity, seed) ->
				new FluidHandlerItemForestry(
						stack,
						EnumContainerType.CAN
						).getFluidInTank(0).isEmpty() ? 0.0F : 1.0F
				);

		ItemProperties.register(
				waxCapsule,
				new ResourceLocation(Constants.ASSETS, "filled"),
				(stack, level, entity, seed) ->
				new FluidHandlerItemForestry(
						stack,
						EnumContainerType.CAPSULE
						).getFluidInTank(0).isEmpty() ? 0.0F : 1.0F
				);

		ItemProperties.register(
				refractoryCapsule,
				new ResourceLocation(Constants.ASSETS, "filled"),
				(stack, level, entity, seed) ->
				new FluidHandlerItemForestry(
						stack,
						EnumContainerType.REFRACTORY
						).getFluidInTank(0).isEmpty() ? 0.0F : 1.0F
				);

		// Cocoon growth-stage predicate.
		ItemProperties.register(
				ItemRegistration.COCOON_GE.get(),
				new ResourceLocation(Constants.ASSETS, "cocoon"),
				(stack, level, entity, seed) ->
				dragonshoard.arboretum.lepidopterology.items
				.ItemButterflyGE.getAge(stack) / 3.0F
				);

		// Tree germlings and pollen.
		Item saplingItem = ItemRegistration.SAPLING.get();
		Item pollenItem = ItemRegistration.POLLEN_FERTILE.get();

		ModelManager.getInstance().registerItemModel(saplingItem, 0);
		ModelManager.getInstance().registerItemModel(
				pollenItem, 0, "pollen"
				);

		ItemProperties.register(
				saplingItem,
				new ResourceLocation(Constants.ASSETS, "tree"),
				(stack, level, entity, seed) -> {
					if (!TreeManager.treeRoot.isMember(stack)) {
						return 1.0F / TreeDefinition.VALUES.length;
					}

					IAlleleTreeSpecies species = TreeGenome.getSpecies(stack);

					for (int i = 0; i < TreeDefinition.VALUES.length; i++) {
						if (TreeDefinition.VALUES[i]
								.getUID()
								.equals(species.getUID())) {
							return (i + 1.0F) / TreeDefinition.VALUES.length;
						}
					}

					return 1.0F / TreeDefinition.VALUES.length;
				}
				);

		// Honeycomb damage predicate.
		ItemProperties.register(
				ItemRegistration.BEE_COMBS.get(),
				new ResourceLocation(Constants.ASSETS, "comb"),
				(stack, level, entity, seed) ->
				stack.getDamageValue()
				);

		// Hive variant predicate.
		var hiveItem = BlockRegistration.BEEHIVES.get().asItem();

		ModelManager.getInstance().registerItemModel(hiveItem, 0);

		ItemProperties.register(
				hiveItem,
				new ResourceLocation(Constants.ASSETS, "hive"),
				(stack, level, entity, seed) -> {
					CompoundTag stateTag =
							stack.getTagElement("BlockStateTag");

					if (stateTag == null) {
						return 0.0F;
					}

					String hiveName = stateTag.getString("hive");

					for (HiveType hive : HiveType.VALUES) {
						if (hive.getSerializedName().equals(hiveName)) {
							return (float) hive.ordinal();
						}
					}

					return 0.0F;
				}
				);

		// Pipette filled-state predicate.
		ItemProperties.register(
				ItemRegistration.PIPETTE.get(),
				new ResourceLocation(Constants.ASSETS, "filled"),
				(stack, level, entity, seed) ->
				FluidUtil.getFluidContained(stack)
				.filter(fluid -> !fluid.isEmpty())
				.map(fluid -> 1.0F)
				.orElse(0.0F)
				);

		// Botanist database: the Master edition uses a separate handheld icon.
		ItemProperties.register(
				ItemRegistration.BOTANY_DATABASE.get(),
				new ResourceLocation(Constants.ASSETS, "master"),
				(stack, level, entity, seed) ->
				dragonshoard.arboretum.botany.items.ItemDatabaseBotany.isMaster(stack)
						? 1.0F : 0.0F
				);

		// Botany gardening materials are metadata variants of botany_misc.
		ItemProperties.register(
				ItemRegistration.BOTANY_GARDENING_MISC.get(),
				new ResourceLocation(Constants.ASSETS, "botany_misc"),
				(stack, level, entity, seed) -> stack.getDamageValue()
				);
	}

	// ---------------------------------------------------------------------
	// Model and renderer event handlers
	// ---------------------------------------------------------------------

	@Override
	public void registerItemAndBlockColors() {
		/*
		 * Color handlers are registered through RegisterColorHandlersEvent.
		 * See the event handlers below.
		 */
	}

	@SubscribeEvent
	public static void registerAdditionalModels(
			ModelEvent.RegisterAdditional event
			) {

        // Shared full-height source model used to bake individual Forestry door items.
        event.register(new ModelResourceLocation(
                new ResourceLocation(Constants.ASSETS, "door"),
                "inventory"
        ));

        // Shared lower/upper door geometry used by the added Forestry wood species.
        for (String model : new String[] {
                "door_bottom",
                "door_bottom_rh",
                "door_top",
                "door_top_rh"
        }) {
            // Register the actual model resource, not a ModelResourceLocation.
            // A ModelResourceLocation is interpreted as a blockstate ID and
            // makes ModelBakery search blockstates/block/arboriculture/*.json.
            event.register(new ResourceLocation(
                    Constants.ASSETS,
                    "block/arboriculture/" + model
            ));
        }

        // Shared world-space stair geometry used by the additional Forestry wood stairs.
        // These models are read by WoodModelBaker during ModifyBakingResult.
        for (String model : new String[] {
                "stairs",
                "stairs_inner",
                "stairs_outer"
        }) {
            event.register(new ResourceLocation(
                    Constants.ASSETS,
                    "block/arboriculture/" + model
            ));
        }

        // Shared source model used to bake the individual Forestry stair items.
        event.register(new ModelResourceLocation(
                new ResourceLocation(Constants.ASSETS, "stairs"),
                "inventory"
        ));

        // Each Forestry door item receives its own retextured inventory model.
        for (var door : BlockRegistration.DOORS) {
            event.register(new ModelResourceLocation(
                    ForgeRegistries.ITEMS.getKey(door.get().asItem()),
                    "inventory"
            ));
        }

        // Stair items are assigned unique generated model locations by
        // WoodModelBaker, so ModelBakery must load those locations as well.
        for (var stair : BlockRegistration.STAIRS) {
            event.register(new ModelResourceLocation(
                    ForgeRegistries.ITEMS.getKey(stair.get().asItem()),
                    "inventory"
            ));
        }
        for (var stair : BlockRegistration.STAIRS_FIREPROOF) {
            event.register(new ModelResourceLocation(
                    ForgeRegistries.ITEMS.getKey(stair.get().asItem()),
                    "inventory"
            ));
        }
        for (var stair : BlockRegistration.STAIRS_VANILLA_FIREPROOF) {
            event.register(new ModelResourceLocation(
                    ForgeRegistries.ITEMS.getKey(stair.get().asItem()),
                    "inventory"
            ));
        }

        // Load the custom inventory models selected by the log ItemModelShaper
        // mappings. Normal and fireproof logs share one model per wood type.
        Set<String> logModelPaths = new HashSet<>();
        for (var log : BlockRegistration.LOGS) {
            logModelPaths.add("log/" + log.get().getWoodType(0).getSerializedName());
        }
        for (var log : BlockRegistration.LOGS_FIREPROOF) {
            logModelPaths.add("log/" + log.get().getWoodType(0).getSerializedName());
        }
        for (String modelPath : logModelPaths) {
            event.register(new ModelResourceLocation(
                    new ResourceLocation(Constants.ASSETS, modelPath),
                    "inventory"
            ));
        }
        
		event.register(new ModelResourceLocation(
				new ResourceLocation(
						Constants.ASSETS,
						"liquids/can_empty"
						),
				"inventory"
				));

		event.register(new ModelResourceLocation(
				new ResourceLocation(
						Constants.ASSETS,
						"liquids/capsule_empty"
						),
				"inventory"
				));

		event.register(new ModelResourceLocation(
				new ResourceLocation(
						Constants.ASSETS,
						"liquids/refractory_empty"
						),
				"inventory"
				));

		event.register(new ResourceLocation(
				Constants.ASSETS,
				"item/can"
				));
		event.register(new ResourceLocation(
				Constants.ASSETS,
				"item/capsule"
				));
		event.register(new ResourceLocation(
				Constants.ASSETS,
				"item/refractory"
				));
		// Botany gardening tools and material variants.
		String[] botanyItemModels = {
				"misc/powder_ash",
				"misc/powder_pulp",
				"misc/powder_mulch",
				"misc/powder_sulphur",
				"misc/powder_fertiliser",
				"misc/powder_compost",
				"misc/mortar",
				"misc/weedkiller"
		};

		for (String model : botanyItemModels) {
			event.register(new ResourceLocation(
					Constants.ASSETS,
					"item/" + model
					));
		}

		// Botany plant item models.
		String[] plantModels = {
		    "weeds",
		    "weeds_long",
		    "weeds_very_long",
		    "dead_flower",
		    "decaying_flower"
		};

		for (String model : plantModels) {
		    event.register(
		            new ResourceLocation(
		                    Constants.ASSETS,
		                    "item/" + model
		            )
		    );
		}

		// Botany soil item models.
		String[] soilFolders = {
		    "soil",
		    "loam",
		    "flowerbed",
		    "soil_no_weed",
		    "loam_no_weed",
		    "flowerbed_no_weed"
		};

		String[] soilVariants = {
		    "normal",
		    "acid",
		    "acid_damp",
		    "acid_dry",
		    "alkaline",
		    "alkaline_damp",
		    "alkaline_dry",
		    "damp",
		    "dry"
		};
		
		// Botany flower item models.
		for (EnumFlowerType flowerType : EnumFlowerType.VALUES) {
		    String folder = flowerType.getSections() > 1
		            ? "double/"
		            : "";

		    event.register(
		            new ResourceLocation(
		                    Constants.ASSETS,
		                    "item/flowers/" + folder + flowerType.getName()
		            )
		    );
		}

		// Shared seed and pollen item models.
		event.register(
		        new ResourceLocation(
		                Constants.ASSETS,
		                "item/flowers/seed"
		        )
		);

		event.register(
		        new ResourceLocation(
		                Constants.ASSETS,
		                "item/flowers/pollen"
		        )
		);

		for (String folder : soilFolders) {
		    for (String variant : soilVariants) {
		        event.register(
		                new ResourceLocation(
		                        Constants.ASSETS,
		                        "item/" + folder + "/" + variant
		                )
		        );
		    }
		}
	}

	@SubscribeEvent
	public static void onBakeModels(
			ModelEvent.ModifyBakingResult event
			) {
		ModelManager.getInstance().onBakeModels(event);
	}

	@SubscribeEvent
	public static void registerNaturalistChestLayer(
			EntityRenderersEvent.RegisterLayerDefinitions event
			) {
		event.registerLayerDefinition(
				RenderNaturalistChest.LAYER_LOCATION,
				RenderNaturalistChest::createLayer
				);
	}

	@SubscribeEvent
	public static void registerBlockEntityRenderers(
			EntityRenderersEvent.RegisterRenderers event
			) {
		event.registerBlockEntityRenderer(
				BlockEntityRegistration.ANALYZER.get(),
				context -> new RenderAnalyzer(
						context,
						"textures/block/analyzer_"
						)
				);


		event.registerBlockEntityRenderer(
				MachineRegistration.getBlockEntity(
						Constants.ASSETS,
						"genetics_lab_machine"
						).get(),
				RenderTESRMachine::new
				);


		event.registerBlockEntityRenderer(
				BlockEntityRegistration.APIARIST_CHEST.get(),
				context -> new RenderNaturalistChest(
						context,
						"apiaristchest"
						)
				);

		event.registerBlockEntityRenderer(
				BlockEntityRegistration.ARBORIST_CHEST.get(),
				context -> new RenderNaturalistChest(
						context,
						"arbchest"
						)
				);

		event.registerBlockEntityRenderer(
				BlockEntityRegistration.LEPIDOPTERIST_CHEST.get(),
				context -> new RenderNaturalistChest(
						context,
						"lepichest"
						)
				);

		FactoryDiagnostics.log(
				"Registering factory renderer: bottler"
				);
		event.registerBlockEntityRenderer(
				BlockEntityRegistration.BOTTLER.get(),
				context -> new RenderMachine(
						context,
						Constants.TEXTURE_PATH_BLOCKS + "/bottler_"
						)
				);

		FactoryDiagnostics.log(
				"Registering factory renderer: carpenter"
				);
		event.registerBlockEntityRenderer(
				BlockEntityRegistration.CARPENTER.get(),
				context -> new RenderMachine(
						context,
						Constants.TEXTURE_PATH_BLOCKS + "/carpenter_"
						)
				);

		FactoryDiagnostics.log(
				"Registering factory renderer: centrifuge"
				);
		event.registerBlockEntityRenderer(
				BlockEntityRegistration.CENTRIFUGE.get(),
				context -> new RenderMachine(
						context,
						Constants.TEXTURE_PATH_BLOCKS + "/centrifuge_"
						)
				);

		FactoryDiagnostics.log(
				"Registering factory renderer: fermenter"
				);
		event.registerBlockEntityRenderer(
				BlockEntityRegistration.FERMENTER.get(),
				context -> new RenderMachine(
						context,
						Constants.TEXTURE_PATH_BLOCKS + "/fermenter_"
						)
				);

		FactoryDiagnostics.log(
				"Registering factory renderer: moistener"
				);
		event.registerBlockEntityRenderer(
				BlockEntityRegistration.MOISTENER.get(),
				context -> new RenderMachine(
						context,
						Constants.TEXTURE_PATH_BLOCKS + "/moistener_"
						)
				);

		FactoryDiagnostics.log(
				"Registering factory renderer: squeezer"
				);
		event.registerBlockEntityRenderer(
				BlockEntityRegistration.SQUEEZER.get(),
				context -> new RenderMachine(
						context,
						Constants.TEXTURE_PATH_BLOCKS + "/squeezer_"
						)
				);

		FactoryDiagnostics.log(
				"Registering factory renderer: still"
				);
		event.registerBlockEntityRenderer(
				BlockEntityRegistration.STILL.get(),
				context -> new RenderMachine(
						context,
						Constants.TEXTURE_PATH_BLOCKS + "/still_"
						)
				);

		FactoryDiagnostics.log(
				"Registering factory renderer: rainmaker"
				);
		event.registerBlockEntityRenderer(
				BlockEntityRegistration.RAINMAKER.get(),
				context -> new RenderMill(
						context,
						Constants.TEXTURE_PATH_BLOCKS + "/rainmaker_"
						)
				);
	}

	@SubscribeEvent
	public static void registerBlockColors(
			RegisterColorHandlersEvent.Block event
			) {
		for (var blockEntry : BlockRegistration.BLOCKS.getEntries()) {
			Block block = blockEntry.get();

			if (block instanceof IColoredBlock coloredBlock) {
				event.register(
						(state, level, pos, tintIndex) ->
						coloredBlock.colorMultiplier(
								state,
								level,
								pos,
								tintIndex
								),
						block
						);
			}
		}
		event.register(
				(state, level, pos, tintIndex) ->
				BlockHedge.getColor(
						state.getValue(BlockHedge.VARIANT)
						),
				BlockHedgeRegistration.HEDGE.get()
				);
	}

	@SubscribeEvent
	public static void registerItemColors(
			RegisterColorHandlersEvent.Item event
			) {
		for (var itemEntry : ItemRegistration.ITEMS.getEntries()) {
			Item item = itemEntry.get();

			if (item instanceof IColoredItem coloredItem) {
				event.register(
						coloredItem::getColorFromItemstack,
						item
						);
			}
		}

		for (var blockEntry : BlockRegistration.BLOCKS.getEntries()) {
			Block block = blockEntry.get();

			if (block instanceof BlockHoneyComb honeyComb) {
				event.register(
						honeyComb::getColorFromItemstack,
						block.asItem()
						);
			} else if (block.asItem() instanceof IColoredItem coloredItem) {
				event.register(
						coloredItem::getColorFromItemstack,
						block.asItem()
						);
			}
		}

		registerFluidContainerColor(
				event,
				ItemRegistration.CAN.get(),
				EnumContainerType.CAN
				);

		registerFluidContainerColor(
				event,
				ItemRegistration.CAPSULE.get(),
				EnumContainerType.CAPSULE
				);

		registerFluidContainerColor(
				event,
				ItemRegistration.REFRACTORY.get(),
				EnumContainerType.REFRACTORY
				);

		// Glassware uses its own fluid-handler capability, so it needs a
		// separate color handler from Forestry's cans and capsules.
		event.register((stack, tintIndex) -> {
			if (tintIndex != 1) {
				return 0xFFFFFFFF;
			}

			var fluidStack = FluidUtil.getFluidContained(stack)
					.orElse(net.minecraftforge.fluids.FluidStack.EMPTY);

			if (fluidStack.isEmpty()) {
				return 0xFFFFFFFF;
			}

			FluidType definition = FluidRegistration.getDefinition(
					fluidStack.getFluid()
					);

			return definition == null
					? 0xFFFFFFFF
					: 0xFF000000
						| (definition.getContainerColor() & 0x00FFFFFF);
		}, ItemRegistration.DRINK.get());
		event.register(
				(stack, tintIndex) -> BlockHedge.getColor(0),
				BlockHedgeRegistration.HEDGE_ITEM.get()
				);
	}

	private static void registerFluidContainerColor(
			RegisterColorHandlersEvent.Item event,
			Item item,
			EnumContainerType containerType
			) {
		event.register((stack, tintIndex) -> {
			if (tintIndex != 1) {
				return 0xFFFFFF;
			}

			var fluidStack = new FluidHandlerItemForestry(
					stack,
					containerType
					).getFluidInTank(0);

			if (fluidStack.isEmpty()) {
				return 0xFFFFFF;
			}

			// Preserve the legacy Forestry fluid colors.
			Fluids fluid = Fluids.getFluidDefinition(fluidStack);

			if (fluid != null) {
				return fluid.getParticleColor().getRGB();
			}

			// New registered fluid definitions store the color used by
			// Forestry's cans, wax capsules, and refractory capsules.
			FluidType definition = FluidRegistration.getDefinition(
					fluidStack.getFluid()
					);

			if (definition != null) {
				return 0xFF000000 | definition.getContainerColor();
			}

			ResourceLocation fluidId =
					ForgeRegistries.FLUIDS
					.getKey(fluidStack.getFluid());

			if (fluidId == null) {
				return 0xFFFFFF;
			}

			return switch (fluidId.toString()) {
			case "minecraft:water" -> 0x3F76E4;
			case "minecraft:lava" -> 0xFF6A00;
			default -> 0xFFFFFF;
			};
		}, item);
	}

	public void registerModel(
			Item item,
			int meta,
			ModelResourceLocation modelResourceLocation
			) {
		getItemModelShaper().register(item, modelResourceLocation);
	}

	@Override
	public void reloadSprites() {
		ModelManager.reloadSprites();
	}

	@Override
	public void bindTexture(ResourceLocation location) {
		getMinecraft()
		.getTextureManager()
		.bindForSetup(location);
	}

	@Override
	public boolean checkTexture(ResourceLocation location) {
		return getMinecraft()
				.getResourceManager()
				.getResource(location)
				.isPresent();
	}

	@Override
	@Nullable
	public Level getWorld() {
		return getMinecraft().level;
	}

	@Override
	public Minecraft getMinecraftInstance() {
		return getMinecraft();
	}

	@Override
	public boolean isClient() {
		return true;
	}

	@Override
	public boolean isServer() {
		return false;
	}

	@Override
	public File getDirectory() {
		return getMinecraft().gameDirectory;
	}

	@Override
	public <T extends BlockEntity> void registerTileEntity(
			Class<? extends T> tile,
			ResourceLocation location,
			ClientSupplier<BlockEntityRenderer<T>> rendererSupplier
			) {
		super.registerTileEntity(tile, location, rendererSupplier);
	}

	@Override
	public TextureAtlasSprite getTextureAtlasSprite(
			ResourceLocation location
			) {
		return getMinecraft()
				.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
				.apply(location);
	}

	@Override
	@Nullable
	public Player getPlayer() {
		return getMinecraft().player;
	}

	@Override
	public void preInit() {
		/*
		 * Client reload listeners are registered through
		 * RegisterClientReloadListenersEvent.
		 */
	}

	@Override
	public void init() {
		super.init();
	}

	@Override
	public void registerFluidStateMapper(
			Block block,
			Fluids fluid
			) {
		/*
		 * The old StateMapperBase, ItemMeshDefinition and ModelBakery
		 * registration APIs were removed.
		 *
		 * Fluid block and item models are now defined through blockstate
		 * and item model JSON resources.
		 */
	}

	// ---------------------------------------------------------------------
	// Renderer helper
	// ---------------------------------------------------------------------

	@SuppressWarnings("unchecked")
	private static <T extends TileForestry> void setRenderer(
			MachinePropertiesTesr<T> machineProperties,
			Function<
			BlockEntityRendererProvider.Context,
			? extends BlockEntityRenderer<? super T>
			> rendererFactory
			) {
		machineProperties.setRenderer(context ->
		(BlockEntityRenderer<T>) rendererFactory.apply(context)
				);
	}
	

private void registerDefaultForestryItemModels() {
    for (var entry : ItemRegistration.ITEMS.getEntries()) {
        String itemPath = entry.getId().getPath();

        // Trowels register their inventory models through ItemTrowel,
        // which places their JSON files under models/item/tools/.
        // Do not register them again at the root item-model path.
        if (itemPath.equals("trowel_wood")
                || itemPath.equals("trowel_stone")
                || itemPath.equals("trowel_iron")
                || itemPath.equals("trowel_diamond")
                || itemPath.equals("trowel_gold")) {
            continue;
        }

        ModelManager.getInstance().registerItemModel(
                entry.get(),
                0,
                Constants.ASSETS,
                itemPath
        );
    }

    // Log items have dedicated per-wood inventory models registered by
    // ProxyArboricultureClient. Keep the generic block-item registration from
    // overwriting those custom ItemModelShaper mappings.
    Set<Item> logItems = new HashSet<>();
    for (var log : BlockRegistration.LOGS) {
        logItems.add(log.get().asItem());
    }
    for (var log : BlockRegistration.LOGS_FIREPROOF) {
        logItems.add(log.get().asItem());
    }

    for (var entry : BlockRegistration.BLOCKS.getEntries()) {
        Item item = entry.get().asItem();

        if (item != Items.AIR && !logItems.contains(item)) {
            ModelManager.getInstance().registerItemModel(
                    item,
                    0,
                    Constants.ASSETS,
                    entry.getId().getPath()
            );
        }
    }
}

}