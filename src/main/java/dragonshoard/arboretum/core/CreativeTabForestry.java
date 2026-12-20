
package dragonshoard.arboretum.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import dragonshoard.arboretum.api.apiculture.hives.IHiveRegistry.HiveType;
import dragonshoard.arboretum.api.botany.gardening.EnumAcidity;
import dragonshoard.arboretum.api.botany.gardening.EnumMoisture;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerColor;
import dragonshoard.arboretum.api.core.Tabs;
import dragonshoard.arboretum.apiculture.blocks.BlockBeeHives;
import dragonshoard.arboretum.apiculture.blocks.BlockHoneyComb;
import dragonshoard.arboretum.apiculture.items.EnumHoneyComb;
import dragonshoard.arboretum.apiculture.items.ItemBeeDictionary;
import dragonshoard.arboretum.apiculture.items.ItemBeeGE;
import dragonshoard.arboretum.apiculture.items.ItemHoneyComb;
import dragonshoard.arboretum.apiculture.items.ItemIndustrialHiveFrame;
import dragonshoard.arboretum.arboriculture.blocks.BlockDefaultLeaves;
import dragonshoard.arboretum.arboriculture.items.ItemBlockLeaves;
import dragonshoard.arboretum.arboriculture.items.ItemGermlingGE;
import dragonshoard.arboretum.botany.blocks.BlockSoil;
import dragonshoard.arboretum.botany.blocks.PlantType;
import dragonshoard.arboretum.botany.items.BotanyItems;
import dragonshoard.arboretum.botany.items.CeramicItems;
import dragonshoard.arboretum.botany.items.ItemCeramic;
import dragonshoard.arboretum.botany.items.ItemCeramicBrick;
import dragonshoard.arboretum.botany.items.ItemClay;
import dragonshoard.arboretum.botany.items.ItemDatabaseBotany;
import dragonshoard.arboretum.botany.items.ItemFlowerGE;
import dragonshoard.arboretum.botany.items.ItemInsulatedTube;
import dragonshoard.arboretum.botany.items.ItemPigment;
import dragonshoard.arboretum.botany.items.ItemSoil;
import dragonshoard.arboretum.botany.items.ItemStainedGlass;
import dragonshoard.arboretum.botany.items.ItemWeed;
import dragonshoard.arboretum.core.circuits.EnumCircuitBoardType;
import dragonshoard.arboretum.core.circuits.ItemCircuitBoard;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.core.items.EnumContainerType;
import dragonshoard.arboretum.core.items.ItemBlockForestry;
import dragonshoard.arboretum.core.items.ItemCraftingMaterial;
import dragonshoard.arboretum.core.items.ItemFruit;
import dragonshoard.arboretum.core.items.ItemMisc;
import dragonshoard.arboretum.core.items.ItemOverlay;
import dragonshoard.arboretum.cultivation.items.ItemBlockPlanter;
import dragonshoard.arboretum.decor.BlockHedgeRegistration;
import dragonshoard.arboretum.design.Design;
import dragonshoard.arboretum.design.blocks.BlockDesign;
import dragonshoard.arboretum.design.items.ItemDesign;
import dragonshoard.arboretum.farming.blocks.EnumFarmBlockType;
import dragonshoard.arboretum.farming.items.ItemBlockFarm;
import dragonshoard.arboretum.farming.models.EnumFarmBlockTexture;
import dragonshoard.arboretum.food.items.ItemDrink;
import dragonshoard.arboretum.genetics.item.GeneticsItems;
import dragonshoard.arboretum.genetics.item.ItemDatabase;
import dragonshoard.arboretum.lepidopterology.items.ItemButterflyGE;
import dragonshoard.arboretum.lepidopterology.items.ItemMothDatabase;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.FluidRegistration;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CreativeTabForestry {

	private static final DeferredRegister<CreativeModeTab> TABS =
			DeferredRegister.create(
					Registries.CREATIVE_MODE_TAB,
					Constants.MOD_ID
					);

	private static final boolean AGRICULTURE_ENABLED =
			ModuleHelper.isEnabled(ForestryModuleUids.FARMING);

	private static final boolean APICULTURE_ENABLED =
			ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE);

	private static final boolean ARBORICULTURE_ENABLED =
			ModuleHelper.isEnabled(ForestryModuleUids.ARBORICULTURE);

	private static final boolean LEPIDOPTEROLOGY_ENABLED =
			ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY);

	public static final CreativeModeTab tabForestry =
			createTab(
					"arboretum",
					() -> new ItemStack(ItemRegistration.WRENCH.get()),
					CreativeTabForestry::belongsInForestry
					);
	public static final CreativeModeTab tabFood =
			createTab(
					"food",
					() -> new ItemStack(ItemRegistration.HONEYED_SLICE.get()),
					CreativeTabForestry::belongsInFood
					);
	public static final CreativeModeTab tabCeramic =
			createTab(
					"ceramic",
					() -> new ItemStack(ItemRegistration.BOTANY_CERAMIC.get()),
					CreativeTabForestry::belongsInCeramic
					);

	public static final CreativeModeTab tabBotany =
			createTab(
					"botany",
					() -> new ItemStack(Items.RED_TULIP),
					CreativeTabForestry::belongsInBotany
					);

	public static final CreativeModeTab tabCarpentry =
			createTab(
					"carpentry",
					() -> new ItemStack(ItemRegistration.CARPENTRY_HAMMER.get()),
					CreativeTabForestry::belongsInCarpentry
					);

	public static final CreativeModeTab tabGenetics =
			CreativeModeTab.builder()
			.title(Component.translatable("itemGroup.genetics"))
			.icon(() -> GeneticsItems.EMPTY_SERUM.get(1))
			.withTabsBefore(new ResourceLocation(Constants.MOD_ID, "carpentry"))
			.displayItems((parameters, output) -> {
				// Populate the Genetics tab from Arboretum's central item registry.
				// The old implementation only added the shared misc variants,
				// leaving the actual Genetics tools and databases out of the tab.
				for (RegistryObject<Item> itemEntry : ItemRegistration.ITEMS.getEntries()) {
					String itemName = itemEntry.getId().getPath();

					if (!belongsInGenetics(itemName)) {
						continue;
					}

					Item registeredItem = itemEntry.get();

					if (registeredItem instanceof ItemDatabase databaseItem) {
						output.accept(new ItemStack(databaseItem));

						ItemStack masterDatabase = new ItemStack(databaseItem);
						masterDatabase.setDamageValue(1);
						output.accept(masterDatabase);
					} else if (registeredItem instanceof ItemMisc
							&& itemName.equals("misc")) {
						for (GeneticsItems variant : GeneticsItems.values()) {
							// DNA is intentionally hidden from the Genetics creative tab.
							if (variant == GeneticsItems.DNA) {
								continue;
							}
							output.accept(variant.get(1));
						}
					} else {
						output.accept(registeredItem);
					}
				}

				// Genetics machines are registered through MachineRegistration,
				// not ItemRegistration, so add every machine package explicitly.
				addGeneticsMachineVariants(
						output,
						dragonshoard.arboretum.genetics.modules.ModuleMachine.getPackageGenetic()
				);
				addGeneticsMachineVariants(
						output,
						dragonshoard.arboretum.genetics.modules.ModuleMachine.getPackageAdvGenetic()
				);
				addGeneticsMachineVariants(
						output,
						dragonshoard.arboretum.genetics.modules.ModuleMachine.getPackageLabMachine()
				);
			})
			.build();
	private static final CreativeModeTab agricultureTab =
			AGRICULTURE_ENABLED
			? createTab(
					"agriculture",
					CreativeTabForestry::farmTabIcon,
					CreativeTabForestry::belongsInAgriculture
					)
					: null;

	private static final CreativeModeTab apicultureTab =
			APICULTURE_ENABLED
			? createTab(
					"apiculture",
					() -> new ItemStack(ItemRegistration.BEE_DRONE_GE.get()),
					CreativeTabForestry::belongsInApiculture
					)
					: null;

	private static final CreativeModeTab arboricultureTab =
			ARBORICULTURE_ENABLED
			? createTab(
					"arboriculture",
					() -> new ItemStack(ItemRegistration.SAPLING.get()),
					CreativeTabForestry::belongsInArboriculture
					)
					: null;

	private static final CreativeModeTab lepidopterologyTab =
			LEPIDOPTEROLOGY_ENABLED
			? createTab(
					"lepidopterology",
					() -> new ItemStack(ItemRegistration.BUTTERFLY_GE.get()),
					CreativeTabForestry::belongsInLepidopterology
					)
					: null;

	private CreativeTabForestry() {
	}

	private static CreativeModeTab createTab(
			String name,
			java.util.function.Supplier<ItemStack> icon,
			Predicate<String> itemFilter
			) {
		CreativeModeTab.Builder builder = CreativeModeTab.builder()
				.title(Component.translatable("itemGroup." + name))
				.icon(icon);

		String nextTab = switch (name) {
			case "agriculture" -> "apiculture";
			case "apiculture" -> "arboriculture";
			case "arboriculture" -> "lepidopterology";
			case "lepidopterology" -> "ceramic";
			case "ceramic" -> "botany";
			case "botany" -> "arboretum";
			case "arboretum" -> "food";
			case "food" -> "genetics";
			case "genetics" -> "carpentry";
			default -> null;
		};

		if (nextTab != null) {
			builder.withTabsBefore(
					new ResourceLocation(Constants.MOD_ID, nextTab)
					);
		}

		return builder
				.displayItems((parameters, output) -> {
					// Keep the four basic arboriculture blocks at the front
					// of the Tree tab, matching the original Arboretum order.
					Set<String> arboricultureOpeningItems = Set.of(
							"charcoal",
							"wood_pile",
							"wood_pile_decorative",
							"loam"
							);

					Set<String> lepidopterologyOpeningItems = Set.of(
							"lepidopterist_bag",
							"lepi_database",
							"butterfly_ge",
							"serum_ge",
							"caterpillar_ge",
							"cocoon_ge",
							"butterfly_chest"
							);

					Set<String> foodOpeningItems = Set.of(
							"fruits",
							"honeyed_slice",
							"ambrosia",
							"honey_pot",
							"drink",
							"hops"
							);

					if (name.equals("arboretum")) {
						addItemsInOrder(output, List.of(
								"fertilizer_bio", "fertilizer_compound", "apatite",
								"ingot_copper", "ingot_tin", "ingot_bronze",
								"wrench", "pipette", "sturdy_machine", "hardened_machine",
								"impregnated_casing", "flexible_casing",
								"crafting_material", "naturalist_helmet",
								"peat", "ash", "bituminous_peat",
								"gear_bronze", "gear_copper", "gear_tin",
								"chipsets", "soldering_iron", "thermionic_tubes",
								"carton", "oak_stick", "wood_pulp", "broken_bronze_pickaxe",
								"broken_bronze_shovel", "bronze_pickaxe", "bronze_shovel",
								"kit_shovel", "kit_pickaxe", "mouldy_wheat", "decaying_wheat", 
								"mulch", "iodine_capsule", "phosphor", "refractory_wax",
								"analyzer", "escritoire", "bog_earth", "humus",
								"resources_apatite", "resources_copper", "resources_tin",
								"resource_storage_apatite", "resource_storage_copper",
								"resource_storage_tin", "resource_storage_bronze", "ash_brick",
								"ash_stairs"
								));
						addFluidContainersInOrder(output);
						addItemsInOrder(output, List.of(
								"bottler", 
								"carpenter", "centrifuge", "fermenter", "moistener", "squeezer", 
								"still", "rainmaker", "fabricator", "raintank", "arboretum", 
								"farm_crops", "farm_mushroom", "farm_gourd", "farm_nether", 
								"farm_ender", "peat_bog", "miner_bag", "miner_bag_t2", 
								"digger_bag", "digger_bag_t2", "forester_bag", "forester_bag_t2", 
								"hunter_bag", "hunter_bag_t2", "adventurer_bag", "adventurer_bag_t2", "builder_bag", "builder_bag_t2", 
								"genetic_filter",
								"habitat_former", "habitat_screen", "crate", "engine_peat", 
								"engine_biogas", "engine_clockwork", "database" 
								));
						addFactoryMachineVariants(output);
					} else if (name.equals("food")) {
						addItemsInOrder(output, List.of(
								"fruits",
								"honeyed_slice",
								"ambrosia",
								"honey_pot",
								"drink",
								"hops"
								));
					} else if (name.equals("arboriculture")) {
						addItemsInOrder(output, List.of(
								"charcoal",
								"wood_pile",
								"wood_pile_decorative",
								"loam"
								));
						output.accept(BlockHedgeRegistration.HEDGE_ITEM.get());
					} else if (name.equals("lepidopterology")) {
						addItemsInOrder(output, List.of(
								"lepidopterist_bag",
								"lepi_database",
								"butterfly_ge",
								"serum_ge",
								"caterpillar_ge",
								"cocoon_ge",
								"butterfly_chest"
								));

					}

					for (RegistryObject<Item> item :
						ItemRegistration.ITEMS.getEntries()) {

						Item registeredItem = item.get();

						// Keep the vanilla Oak Fence out of the Machines tab even if
						// it is exposed through a shared Arboretum item registration.
						if (name.equals("arboretum") && registeredItem == Items.OAK_FENCE) {
							continue;
						}

						String itemName = item.getId().getPath();
						if ((name.equals("arboretum") && forestryOpeningItems().contains(itemName))
								|| (name.equals("food") && foodOpeningItems.contains(itemName))
								|| (name.equals("arboriculture")
										&& arboricultureOpeningItems.contains(itemName))
								|| (name.equals("lepidopterology")
										&& lepidopterologyOpeningItems.contains(itemName))) {
							continue;
						}


						if (itemFilter.test(itemName)) {

							// Botany flower, pollen and seed species.
							if (registeredItem instanceof ItemDesign designItem
									&& (itemName.equals("carpentry")
										|| itemName.equals("carpentry_panel")
										|| itemName.equals("ceramic_pattern"))) {
								BlockDesign designBlock =
										(BlockDesign) designItem.getBlock();

								for (var design : Design.getDesignManager().getSortedDesigns()) {
									output.accept(designBlock.getCreativeStack(design));
								}
							} else if (registeredItem instanceof ItemFlowerGE flowerItem) {
								NonNullList<ItemStack> flowerStacks =
										NonNullList.create();

								flowerItem.addCreativeItems(flowerStacks, true);
								flowerStacks.forEach(output::accept);

								// Botany insulated tube material and insulation combinations.
							} else if (registeredItem instanceof ItemInsulatedTube tubeItem) {
								List<ItemStack> tubeStacks = new ArrayList<>();

								tubeItem.addCreativeItems(tubeStacks);
								tubeStacks.forEach(output::accept);

								// All soil acidity and moisture combinations.
							} else if (registeredItem instanceof ItemSoil) {
								for (EnumAcidity acidity : EnumAcidity.values()) {
									for (EnumMoisture moisture : EnumMoisture.values()) {
										ItemStack stack = new ItemStack(registeredItem);

										BlockSoil.applySoilState(
												stack,
												acidity,
												moisture
												);

										output.accept(stack);
									}
								}

								// All plant types.
							} else if (registeredItem instanceof ItemWeed) {
								for (PlantType type : PlantType.values()) {
									ItemStack stack = new ItemStack(registeredItem);
									stack.setDamageValue(type.ordinal());
									output.accept(stack);
								}

								// Regular and Master Botanist Databases.
							} else if (registeredItem instanceof ItemDatabaseBotany) {
								output.accept(ItemDatabaseBotany.createStack(false));
								output.accept(ItemDatabaseBotany.createStack(true));

								// Botany miscellaneous materials.
							} else if (registeredItem instanceof ItemMisc
									&& itemName.equals("botany_misc")) {
								for (BotanyItems type : BotanyItems.values()) {
									output.accept(type.get(1));
								}

								// Colored stained glass.
							} else if (registeredItem instanceof ItemPigment) {
								for (EnumFlowerColor color : EnumFlowerColor.values()) {
									ItemStack stack = new ItemStack(registeredItem);
									stack.setDamageValue(color.ordinal());
									output.accept(stack);
									}
							} else if (registeredItem instanceof ItemStainedGlass) {
								for (EnumFlowerColor color : EnumFlowerColor.values()) {
									ItemStack stack = new ItemStack(registeredItem);
									stack.setDamageValue(color.ordinal());
									output.accept(stack);
								}

							} else if (registeredItem instanceof ItemMisc
									&& itemName.equals("ceramic_misc")) {
								// Add the active ceramic material variants, including Ceramic Mortar.
								for (CeramicItems type : CeramicItems.values()) {
									output.accept(type.get(1));
								}

							} else if (registeredItem instanceof ItemCeramic) {
								// Each ceramic colour is a separate metadata variant.
								for (EnumFlowerColor color : EnumFlowerColor.values()) {
									ItemStack stack = new ItemStack(registeredItem);
									stack.setDamageValue(color.ordinal());
									output.accept(stack);
								}
							} else if (registeredItem instanceof ItemClay clayItem) {
								// Add every flower-coloured clay variant to the Ceramic tab.
								for (EnumFlowerColor color : EnumFlowerColor.values()) {
									ItemStack stack = new ItemStack(clayItem);
									stack.setDamageValue(color.ordinal());
									output.accept(stack);
								}
							} else if (registeredItem instanceof ItemCeramicBrick ceramicBrickItem) {
								// Include coloured tiles and every available brick pattern.
								NonNullList<ItemStack> ceramicBricks = NonNullList.create();
								((dragonshoard.arboretum.botany.blocks.BlockCeramicBrick)
										ceramicBrickItem.getBlock()).addCreativeItems(ceramicBricks);
								ceramicBricks.forEach(output::accept);

							} else if (registeredItem instanceof ItemBlockFarm) {
								// Damage selects the farm component; FarmBlock stores its material.
								for (EnumFarmBlockType type : EnumFarmBlockType.values()) {
									// Farm bands are generated by the completed multiblock,
									// not placed or crafted as a separate farm component.
									if (type == EnumFarmBlockType.BAND) {
										continue;
									}

									for (EnumFarmBlockTexture texture : EnumFarmBlockTexture.values()) {
										ItemStack stack = new ItemStack(registeredItem);
										stack.getOrCreateTag().putInt("Damage", type.ordinal());
										texture.saveToCompound(stack.getOrCreateTag());
										output.accept(stack);
									}
								}

							} else if (registeredItem instanceof ItemGermlingGE germlingItem) {
								net.minecraft.core.NonNullList<ItemStack> germlingStacks =
										net.minecraft.core.NonNullList.create();
								germlingItem.addCreativeItems(germlingStacks, true);
								germlingStacks.forEach(output::accept);
							} else if (registeredItem instanceof ItemBlockLeaves leavesItem
									&& leavesItem.getBlock() instanceof BlockDefaultLeaves leavesBlock) {
								int variantCount =
										leavesBlock.getVariant().getAllowedValues().size();
								for (int variant = 0; variant < variantCount; variant++) {
									ItemStack stack = new ItemStack(registeredItem);
									stack.setDamageValue(variant);
									output.accept(stack);
								}
							} else if (registeredItem instanceof ItemButterflyGE butterflyItem) {
								List<ItemStack> butterflyStacks = new ArrayList<>();
								net.minecraft.core.NonNullList<ItemStack> creativeStacks =
										net.minecraft.core.NonNullList.create();
								// Show every butterfly species in the Butterfly creative tab, including secret species.
								butterflyItem.addCreativeItems(creativeStacks, !itemName.equals("butterfly_ge"));
								butterflyStacks.addAll(creativeStacks);

								if (itemName.equals("cocoon_ge")) {
									butterflyStacks.sort(
											java.util.Comparator.comparingInt(
													ItemButterflyGE::getAge
													).reversed()
											);
								}

								butterflyStacks.forEach(output::accept);
							} else if (registeredItem instanceof ItemBeeDictionary) {
								output.accept(ItemBeeDictionary.createStack(false));
								output.accept(ItemBeeDictionary.createStack(true));
							} else if (registeredItem instanceof ItemBeeGE beeItem) {
								List<ItemStack> beeStacks = new ArrayList<>();
								beeItem.addCreativeItems(beeStacks, true);
								beeStacks.forEach(output::accept);
							} else if (registeredItem instanceof ItemOverlay overlayItem) {
								List<ItemStack> overlayStacks = new ArrayList<>();
								overlayItem.addCreativeItems(overlayStacks, true);
								overlayStacks.forEach(output::accept);
							} else if (registeredItem instanceof ItemHoneyComb honeyCombItem) {
								for (EnumHoneyComb comb : EnumHoneyComb.VALUES) {
									if (!comb.isSecret() || Config.isDebug) {
										output.accept(honeyCombItem.get(comb, 1));
									}
								}
							} else if (registeredItem instanceof ItemBlockForestry<?> blockItem
									&& blockItem.getBlock() instanceof BlockBeeHives) {
								for (HiveType hive : HiveType.VALUES) {
									ItemStack stack = new ItemStack(blockItem);
									stack.setDamageValue(hive.ordinal());
									CompoundTag stateTag = new CompoundTag();
									stateTag.putString("hive", hive.getSerializedName());
									stack.getOrCreateTag().put("BlockStateTag", stateTag);
									output.accept(stack);
								}
							} else if (registeredItem instanceof ItemBlockForestry<?> blockItem
									&& blockItem.getBlock() instanceof BlockHoneyComb combBlock) {
								for (EnumHoneyComb comb : EnumHoneyComb.VALUES) {
									if (comb.ordinal() >= combBlock.minMeta
											&& comb.ordinal() < combBlock.minMeta + 16
											&& (!comb.isSecret() || Config.isDebug)) {
										output.accept(combBlock.get(comb));
									}
								}
							} else if (registeredItem instanceof ItemDrink drinkItem) {
								List<ItemStack> drinkStacks = new ArrayList<>();
								drinkItem.addCreativeVariants(drinkStacks);
								drinkStacks.forEach(output::accept);
							} else {
								output.accept(registeredItem);
							}
						}
					}
				})
				.build();
	}


	private static ItemStack farmTabIcon() {
		ItemStack stack = new ItemStack(BlockRegistration.FARM.get());
		stack.setDamageValue(EnumFarmBlockType.PLAIN.ordinal());
		EnumFarmBlockTexture.BRICK_STONE.saveToCompound(stack.getOrCreateTag());
		return stack;
	}

	private static void addFluidContainersInOrder(CreativeModeTab.Output output) {
		addFluidContainer(output, EnumContainerType.CAN, ItemRegistration.CAN.get());
		addFluidContainer(output, EnumContainerType.CAPSULE, ItemRegistration.CAPSULE.get());
		addFluidContainer(output, EnumContainerType.REFRACTORY, ItemRegistration.REFRACTORY.get());
	}

	private static void addFluidContainer(
			CreativeModeTab.Output output,
			EnumContainerType type,
			Item item
			) {
		output.accept(item);

		for (Fluids fluid : Fluids.values()) {
			ItemStack filledContainer = ModuleFluids.getItems().getContainer(type, fluid);
			if (!filledContainer.isEmpty()) {
				output.accept(filledContainer);
			}
		}

		// Include the newer data-driven Forestry liquids as well as the legacy Fluids enum.
		for (dragonshoard.arboretum.core.fluids.FluidType definition
				: FluidRegistration.getRegisteredDefinitions()) {
			if (!definition.canPlaceIn(type)
						|| definition.getFluid() == null) {
					continue;
			}

			ItemStack filledContainer = ModuleFluids.getItems().getContainer(
					type,
					definition.getFluid()
					);
			if (!filledContainer.isEmpty()) {
				output.accept(filledContainer);
			}
		}

		// Vanilla water and lava are not part of Forestry's Fluids enum,
		// but their filled containers are valid creative-tab variants too.
		addVanillaFluidContainer(
				output,
				type,
				net.minecraft.world.level.material.Fluids.WATER
				);
		addVanillaFluidContainer(
				output,
				type,
				net.minecraft.world.level.material.Fluids.LAVA
				);
	}

	private static Set<String> forestryOpeningItems() {
		return Set.of(
				"fertilizer_bio", "fertilizer_compound", "apatite",
				"ingot_copper", "ingot_tin", "ingot_bronze",
				"wrench", "pipette", "sturdy_machine", "hardened_machine",
				"impregnated_casing", "flexible_casing", "crafting_material",
				"naturalist_helmet", "peat", "ash", "bituminous_peat",
				"gear_bronze", "gear_copper", "gear_tin", "chipsets",
				"soldering_iron", "thermionic_tubes", "carton", "oak_stick",
				"wood_pulp", "broken_bronze_pickaxe", "broken_bronze_shovel",
				"bronze_pickaxe", "bronze_shovel", "kit_shovel", "kit_pickaxe",
				"mouldy_wheat", "decaying_wheat", "mulch", "iodine_capsule",
				"phosphor", "refractory_wax", "analyzer", "escritoire",
				"bog_earth", "humus", "resources_apatite", "resources_copper",
				"resources_tin", "resource_storage_apatite", "resource_storage_copper",
				"resource_storage_tin", "resource_storage_bronze", "ash_brick",
				"ash_stairs", "can", "capsule", "refractory", "bottler",
				"carpenter", "centrifuge", "fermenter", "moistener", "squeezer",
				"still", "rainmaker", "fabricator", "raintank", "arboretum",
				"farm_crops", "farm_mushroom", "farm_gourd", "farm_nether",
				"farm_ender", "peat_bog", "miner_bag", "miner_bag_t2",
				"digger_bag", "digger_bag_t2", "forester_bag", "forester_bag_t2",
				"hunter_bag", "hunter_bag_t2", "adventurer_bag",
				"adventurer_bag_t2", "builder_bag", "builder_bag_t2",
				"genetic_filter", "habitat_former", "habitat_screen", "crate", "engine_peat",
				"engine_biogas", "engine_clockwork", "database"
				);
	}

	private static void addVanillaFluidContainer(
			CreativeModeTab.Output output,
			EnumContainerType type,
			Fluid fluid
			) {
		ItemStack filledContainer =
				ModuleFluids.getItems().getContainer(type, fluid);
		if (!filledContainer.isEmpty()) {
			output.accept(filledContainer);
		}
	}

	private static void addItemsInOrder(
			CreativeModeTab.Output output,
			List<String> itemNames) {
		for (String itemName : itemNames) {
			for (RegistryObject<Item> item : ItemRegistration.ITEMS.getEntries()) {
				if (!item.getId().getPath().equals(itemName)) {
					continue;
				}

				Item registeredItem = item.get();
				// Genetics' database belongs in the Genetics tab.
				if (registeredItem instanceof ItemDatabase) {
					continue;
				}
				if (registeredItem instanceof ItemBlockPlanter planterItem) {
					output.accept(planterItem.getBlock().get(false));
					output.accept(planterItem.getBlock().get(true));
				} else if (registeredItem instanceof ItemCraftingMaterial) {
					for (String material : ItemCraftingMaterial.getDefinitions()) {
						output.accept(
								ItemCraftingMaterial.createStack(material, 1)
								);
					}
				} else if (registeredItem instanceof ItemCircuitBoard) {
					for (EnumCircuitBoardType type
							: EnumCircuitBoardType.values()) {
						output.accept(ItemCircuitBoard.createStack(type, 1));
					}
				} else if (registeredItem instanceof ItemFruit) {
					for (ItemFruit.EnumFruit fruit
							: ItemFruit.EnumFruit.VALUES) {
						output.accept(fruit.getStack());
					}
				} else if (registeredItem instanceof ItemOverlay overlayItem) {
					List<ItemStack> variants = new java.util.ArrayList<>();
					overlayItem.addCreativeItems(variants, true);
					variants.forEach(output::accept);
				} else if (registeredItem instanceof ItemButterflyGE butterflyItem) {
					NonNullList<ItemStack> butterflyStacks =
							NonNullList.create();
					butterflyItem.addCreativeItems(butterflyStacks, true);

					if (itemName.equals("cocoon_ge")) {
						butterflyStacks.sort(
								Comparator.comparingInt(
										ItemButterflyGE::getAge
										).reversed()
								);
					}

					butterflyStacks.forEach(output::accept);

				} else if (registeredItem instanceof ItemMothDatabase databaseItem) {
					List<ItemStack> databaseStacks = new ArrayList<>();
					databaseStacks.add(new ItemStack(databaseItem));
					databaseItem.addCreativeVariants(databaseStacks);
					databaseStacks.forEach(output::accept);
				} else if (registeredItem instanceof ItemPigment) {

					for (EnumFlowerColor color : EnumFlowerColor.values()) {
						ItemStack stack = new ItemStack(registeredItem);
						stack.setDamageValue(color.ordinal());
						output.accept(stack);
					}
				} else if (registeredItem instanceof ItemIndustrialHiveFrame industrialFrame) {
					List<ItemStack> frames = new ArrayList<>();
					industrialFrame.addCreativeItems(frames);
					frames.forEach(output::accept);

				} else if (registeredItem instanceof ItemDrink drinkItem) {
					List<ItemStack> drinkStacks = new ArrayList<>();
					drinkItem.addCreativeVariants(drinkStacks);
					drinkStacks.forEach(output::accept);

				} else {
					output.accept(registeredItem);
				}
				break;
			}
		}
	}

	private static boolean belongsInForestry(String name) {
		return !isRemovedGreenhouseItem(name)
				&& !isExcludedFromForestry(name)
				&& !(belongsInAgriculture(name) && AGRICULTURE_ENABLED)
				&& !(belongsInApiculture(name) && APICULTURE_ENABLED)
				&& !(belongsInArboriculture(name) && ARBORICULTURE_ENABLED)
				&& !(belongsInLepidopterology(name) && LEPIDOPTEROLOGY_ENABLED)
				&& !belongsInGenetics(name)
				&& !belongsInBotany(name)
				&& !belongsInCeramic(name)
				&& !belongsInFood(name)
				&& !belongsInCarpentry(name);
	}

	private static boolean isRemovedGreenhouseItem(String name) {
		return Set.of(
				"greenhouse",
				"climatiser",
				"greenhouse_window",
				"greenhouse_window_up"
				).contains(name);
	}

	private static boolean isExcludedFromForestry(String name) {
		return name.equals("sequence")
				|| name.equals("serum")
				|| name.equals("serum_array")
				|| name.equals("punnett_square")
				|| name.equals("ectoplasm")
				|| name.equals("research_note")
				|| name.equals("oak_fence")
				|| name.equals("fence_oak")
				|| (name.contains("oak") && name.contains("fence"))
				|| name.equals("stained_glass")
				|| name.equals("cart_beehouse")
				|| name.equals("sapling")
				|| name.equals("sapling_ge")
				|| name.equals("leaves")
				|| name.startsWith("leaves_default_")
				|| name.startsWith("leaves_default_fruit_")
				|| name.startsWith("leaves_decorative_")
				|| name.startsWith("ash_block_")
				|| name.equals("cocoon")
				|| name.equals("cocoon_solid")
				|| name.equals("mushroom");
	}

	private static boolean belongsInAgriculture(String name) {
		// The Agriculture tab follows the original Forestry layout:
		// it contains only the selectable farm structure block.
		return name.equals("ffarm");
	}

	private static boolean belongsInCeramic(String name) {
		return name.equals("ceramic")
				|| name.equals("ceramic_pattern")
				|| name.equals("ceramic_brick")
				|| name.equals("clay")
				|| name.equals("ceramic_misc");
	}

	private static boolean belongsInFood(String name) {
		return Set.of(
				"fruits",
				"drink",
				"honeyed_slice",
				"ambrosia",
				"honey_pot",
				"hops"
				).contains(name);
	}

	private static boolean belongsInBotany(String name) {
		return name.equals("stained")
				|| name.equals("pigment")
				|| name.equals("botany_database")
				|| name.equals("soil_meter")
				|| name.startsWith("trowel_")
				|| name.equals("botany_misc")
				|| name.equals("insulated_tube")
				|| name.startsWith("botany_")
				|| name.equals("flower")
				|| name.equals("itemflower")
				|| name.equals("seed")
				|| name.equals("botanist_bag")
				|| name.equals("plant")
				|| name.equals("soil")
				|| name.equals("flowerbed")
				|| name.equals("soil_no_weed")
				|| name.equals("loam_no_weed")
				|| name.equals("flowerbed_no_weed")
				|| name.equals("weed");
	}

	private static boolean belongsInCarpentry(String name) {
		return name.equals("carpentry")
				|| name.equals("carpentry_panel")
				|| name.equals("hammer")
				|| name.equals("durable_hammer");
	}

	private static void addGeneticsMachineVariants(
			CreativeModeTab.Output output,
			dragonshoard.arboretum.core.machines.MachineGroup group
			) {
		if (group == null) {
			return;
		}

		for (dragonshoard.arboretum.core.machines.MachinePackage machinePackage
				: group.getPackages()) {
			ItemStack stack = new ItemStack(group.getBlock());
			dragonshoard.arboretum.core.machines.ItemMachine.setMachineType(
					stack,
					machinePackage.getMetadata()
					);
			output.accept(stack);
		}
	}

	private static void addFactoryMachineVariants(CreativeModeTab.Output output) {
		dragonshoard.arboretum.core.machines.BlockMachine machineBlock =
				dragonshoard.arboretum.factory.ModuleFactory.blockMachine;

		if (machineBlock == null) {
			return;
		}

		for (dragonshoard.arboretum.core.machines.MachinePackage machinePackage
				: machineBlock.getGroup().getPackages()) {
			ItemStack stack = new ItemStack(machineBlock);
			dragonshoard.arboretum.core.machines.ItemMachine.setMachineType(
					stack,
					machinePackage.getMetadata()
					);
			output.accept(stack);
		}
	}

	private static boolean belongsInGenetics(String name) {
		return Set.of(
				"analyst",
				"registry",
				"master_registry",
				"genetics_database",
				"misc"
				).contains(name);
	}

	private static boolean belongsInApiculture(String name) {
		return name.startsWith("bee_")
				|| name.startsWith("beehive")
				|| name.startsWith("alveary_")
				|| name.startsWith("apiarist_")
				|| name.equals("apiary")
				|| name.equals("bee_house")
				|| name.equals("bee_chest")
				|| name.equals("candle")
				|| name.equals("stump")
				|| name.equals("habitat_locator")
				|| name.equals("imprinter")
				|| name.equals("bee_dictionary")
				|| name.equals("genesis")
				|| name.startsWith("frame_")
				|| name.equals("honey_drop")
				|| name.equals("honeydew")
				|| name.equals("royal_jelly")
				|| name.equals("wax_cast")
				|| name.equals("propolis")
				|| name.equals("pollen")
				|| name.equals("beeswax")
				|| name.equals("scoop")
				|| name.equals("smoker")
				|| name.equals("portable_alyzer");
	}

	private static boolean belongsInArboriculture(String name) {
		return name.equals("charcoal")
				|| name.equals("wood_pile")
				|| name.equals("wood_pile_decorative")
				|| name.equals("loam")

				|| name.equals("sapling")
				|| name.equals("pollen_fertile")
				|| name.equals("grafter")
				|| name.equals("grafter_proven")
				|| name.equals("tree_chest")

				|| (name.startsWith("leaves_default_")
						&& !name.startsWith("leaves_default_fruit_"))
				|| name.endsWith("_log")
				|| name.endsWith("_fireproof_log")
				|| name.endsWith("_vanilla_fireproof_log")
				|| name.endsWith("_planks")
				|| name.endsWith("_fireproof_planks")
				|| name.endsWith("_vanilla_fireproof_planks")
				|| name.endsWith("_slab")
				|| name.endsWith("_fireproof_slab")
				|| name.endsWith("_vanilla_fireproof_slab")
				|| name.endsWith("_fence")
				|| name.endsWith("_fireproof_fence")
				|| name.endsWith("_vanilla_fireproof_fence")
				|| name.startsWith("fence_gates_")
				|| name.startsWith("stairs_")
				|| name.startsWith("doors_");
	}

	private static boolean belongsInLepidopterology(String name) {
		return name.equals("butterfly_chest")
				|| name.equals("butterfly_ge")
				|| name.equals("serum_ge")
				|| name.equals("caterpillar_ge")
				|| name.equals("cocoon_ge")
				|| name.equals("lepi_database")
				|| name.equals("lepidopterist_bag");
	}

	public static void register(IEventBus modEventBus) {
		TABS.register("arboretum", () -> tabForestry);
		TABS.register("food", () -> tabFood);
		TABS.register("ceramic", () -> tabCeramic);
		TABS.register("botany", () -> tabBotany);
		TABS.register("genetics", () -> tabGenetics);
		TABS.register("carpentry", () -> tabCarpentry);

		if (agricultureTab != null) {
			TABS.register("agriculture", () -> agricultureTab);
		}

		if (lepidopterologyTab != null) {
			TABS.register("lepidopterology", () -> lepidopterologyTab);
		}

		if (apicultureTab != null) {
			TABS.register("apiculture", () -> apicultureTab);
		}



		if (arboricultureTab != null) {
			TABS.register("arboriculture", () -> arboricultureTab);
		}

		TABS.register(modEventBus);

		Tabs.tabAgriculture = agricultureTab;
		Tabs.tabApiculture = apicultureTab;
		Tabs.tabArboriculture = arboricultureTab;
		Tabs.tabLepidopterology = lepidopterologyTab;
		Tabs.tabBotany = tabBotany;
		Tabs.tabGenetics = tabGenetics;
		Tabs.tabCarpentry = tabCarpentry;
	}
}
