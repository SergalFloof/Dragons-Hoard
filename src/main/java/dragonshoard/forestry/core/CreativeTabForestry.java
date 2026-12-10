
package dragonshoard.forestry.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import dragonshoard.forestry.api.core.Tabs;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.apiculture.items.ItemBeeGE;
import dragonshoard.forestry.lepidopterology.items.ItemButterflyGE;
import dragonshoard.forestry.apiculture.items.ItemHoneyComb;
import dragonshoard.forestry.apiculture.items.ItemIndustrialHiveFrame;
import dragonshoard.forestry.apiculture.items.EnumHoneyComb;
import dragonshoard.forestry.apiculture.items.ItemBeeDictionary;
import dragonshoard.forestry.core.items.ItemOverlay;
import dragonshoard.forestry.cultivation.items.ItemBlockPlanter;
import dragonshoard.forestry.decor.BlockHedgeRegistration;
import dragonshoard.forestry.design.Design;
import dragonshoard.forestry.core.items.ItemBlockForestry;
import dragonshoard.forestry.core.items.ItemCraftingMaterial;
import dragonshoard.forestry.core.items.ItemFruit;
import dragonshoard.forestry.core.items.ItemMisc;
import dragonshoard.forestry.arboriculture.items.ItemGermlingGE;
import dragonshoard.forestry.arboriculture.items.ItemBlockLeaves;
import dragonshoard.forestry.arboriculture.blocks.BlockDefaultLeaves;
import dragonshoard.forestry.apiculture.blocks.BlockBeeHives;
import dragonshoard.forestry.apiculture.blocks.BlockHoneyComb;
import dragonshoard.forestry.api.apiculture.hives.IHiveRegistry.HiveType;
import dragonshoard.forestry.core.circuits.EnumCircuitBoardType;
import dragonshoard.forestry.core.circuits.ItemCircuitBoard;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.items.EnumContainerType;
import dragonshoard.forestry.farming.blocks.EnumFarmBlockType;
import dragonshoard.forestry.farming.items.ItemBlockFarm;
import dragonshoard.forestry.farming.models.EnumFarmBlockTexture;
import dragonshoard.forestry.api.botany.gardening.EnumAcidity;
import dragonshoard.forestry.api.botany.gardening.EnumMoisture;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.botany.blocks.BlockSoil;
import dragonshoard.forestry.botany.blocks.PlantType;
import dragonshoard.forestry.botany.items.BotanyItems;
import dragonshoard.forestry.botany.items.CeramicItems;
import dragonshoard.forestry.botany.items.ItemCeramic;
import dragonshoard.forestry.botany.items.ItemFlowerGE;
import dragonshoard.forestry.botany.items.ItemClay;
import dragonshoard.forestry.botany.items.ItemDatabaseBotany;
import dragonshoard.forestry.botany.items.ItemInsulatedTube;
import dragonshoard.forestry.botany.items.ItemPigment;
import dragonshoard.forestry.botany.items.ItemSoil;
import dragonshoard.forestry.botany.items.ItemStainedGlass;
import dragonshoard.forestry.botany.items.ItemWeed;
import dragonshoard.forestry.genetics.item.GeneticsItems;
import dragonshoard.forestry.genetics.item.ItemDatabase;
import dragonshoard.forestry.food.items.ItemDrink;
import dragonshoard.forestry.lepidopterology.items.ItemMothDatabase;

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
                    "forestry",
                    () -> new ItemStack(ItemRegistration.WRENCH.get()),
                    CreativeTabForestry::belongsInForestry
            );
    public static final CreativeModeTab tabBotany =
            createTab(
                    "botany",
                    () -> new ItemStack(ItemRegistration.BOTANY_DATABASE.get()),
                    CreativeTabForestry::belongsInBotany
            );
    
    public static final CreativeModeTab tabGenetics =
            CreativeModeTab.builder()
                    .title(Component.translatable("genetics.tab.genetics"))
                    .icon(() -> GeneticsItems.EMPTY_SERUM.get(1))
                    .displayItems((parameters, output) -> {
                        for (GeneticsItems item : GeneticsItems.values()) {
                            ItemStack geneticsStack = item.get(1);

                            if (geneticsStack.getItem() instanceof ItemDatabase databaseItem) {
                                // Regular Gene Database
                                output.accept(new ItemStack(databaseItem));

                                // Master Gene Database
                                ItemStack masterGeneDatabase = new ItemStack(databaseItem);
                                masterGeneDatabase.setDamageValue(1);
                                output.accept(masterGeneDatabase);
                            } else {
                                output.accept(geneticsStack);
                            }
                        }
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

        if (name.equals("lepidopterology")) {
            builder.withTabsBefore(
                    new ResourceLocation(Constants.MOD_ID, "arboriculture")
            );
        }

        return builder
                .displayItems((parameters, output) -> {
                    // Keep the four basic arboriculture blocks at the front
                    // of the Tree tab, matching the original Forestry order.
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

                    if (name.equals("forestry")) {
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
                                "fruits", "analyzer", "escritoire", "bog_earth", "humus", 
                                "resources_apatite", "resources_copper", "resources_tin", 
                                "resource_storage_apatite", "resource_storage_copper", 
                                "resource_storage_tin", "resource_storage_bronze", "ash_brick", 
                                "drink", "ash_stairs"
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
                                "genetic_filter", "honeyed_slice", "ambrosia", "honey_pot", 
                                "habitat_former", "habitat_screen", "crate","engine_peat", 
                                "engine_biogas", "engine_clockwork", "database" 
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

                        String itemName = item.getId().getPath();
                        if ((name.equals("forestry") && forestryOpeningItems().contains(itemName))
                                || (name.equals("arboriculture")
                                    && arboricultureOpeningItems.contains(itemName))
                                || (name.equals("lepidopterology")
                                    && lepidopterologyOpeningItems.contains(itemName))) {
                            continue;
                        }

                        if (itemFilter.test(itemName)) {
                        	if (itemFilter.test(itemName)) {

                        	    // Botany flower, pollen and seed species.
                        	    if (registeredItem instanceof ItemFlowerGE flowerItem) {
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

                        	    // Ceramic mortar.
                        	    } else if (registeredItem instanceof ItemMisc
                        	            && itemName.equals("misc_ceramic")) {
                        	        for (CeramicItems type : CeramicItems.values()) {
                        	            output.accept(type.get(1));
                        	        }

                        	    // Colored ceramic.
                        	    } else if (registeredItem instanceof ItemCeramic) {
                        	        for (EnumFlowerColor color : EnumFlowerColor.values()) {
                        	            ItemStack stack = new ItemStack(registeredItem);
                        	            stack.setDamageValue(color.ordinal());
                        	            output.accept(stack);
                        	        }

                        	    // Colored stained glass.
                        	    } else if (registeredItem instanceof ItemStainedGlass) {
                        	        for (EnumFlowerColor color : EnumFlowerColor.values()) {
                        	            ItemStack stack = new ItemStack(registeredItem);
                        	            stack.setDamageValue(color.ordinal());
                        	            output.accept(stack);
                        	        }

                        	    // Ceramic brick designs and color combinations.
                        	    } else if (itemName.equals("ceramic_brick")) {
                        	        NonNullList<ItemStack> brickStacks =
                        	                NonNullList.create();

                        	        BlockRegistration.BOTANY_CERAMIC_BRICK.get()
                        	                .addCreativeItems(brickStacks);

                        	        brickStacks.forEach(output::accept);

                        	    // Every available ceramic pattern.
                        	    } else if (itemName.equals("ceramic_pattern")) {
                        	        for (var design : Design.getDesignManager().getSortedDesigns()) {
                        	            output.accept(
                        	                    BlockRegistration.BOTANY_CERAMIC_PATTERN.get()
                        	                            .getCreativeStack(design)
                        	            );
                        	        }

                        	    } else if (registeredItem instanceof ItemBlockFarm) {

                                    for (EnumFarmBlockTexture texture : EnumFarmBlockTexture.values()) {
                                        ItemStack stack = new ItemStack(registeredItem);
                                        stack.setDamageValue(type.ordinal());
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
                                butterflyItem.addCreativeItems(creativeStacks, true);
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
                "phosphor", "refractory_wax", "fruits", "analyzer", "escritoire",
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
                "genetic_filter", "honeyed_slice", "ambrosia", "honey_pot",
                "habitat_former", "habitat_screen", "crate", "engine_peat",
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
                } else if (registeredItem instanceof ItemClay
                        || registeredItem instanceof ItemPigment) {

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
                && !belongsInBotany(name);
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
        return name.equals("research_note")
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
    
    private static boolean belongsInBotany(String name) {
        return name.equals("ceramic")
                || name.equals("ceramic_pattern")
                || name.equals("stained")
                || name.equals("ceramic_brick")
                || name.equals("clay")
                || name.equals("pigment")
                || name.equals("misc_ceramic")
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
    
    private static boolean belongsInGenetics(String name) {
        return Set.of(
                "serum",
                "serum_array",
                "analyst",
                "registry",
                "master_registry",
                "misc",
                "sequence",
                "punnett_square"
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
        TABS.register("forestry", () -> tabForestry);
        TABS.register("botany", () -> tabBotany);
        TABS.register("genetics", () -> tabGenetics);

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
    }
}
