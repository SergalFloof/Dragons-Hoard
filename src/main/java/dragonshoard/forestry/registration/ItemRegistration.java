package dragonshoard.forestry.registration;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.lepidopterology.EnumFlutterType;
import dragonshoard.forestry.api.storage.BackpackManager;
import dragonshoard.forestry.api.storage.EnumBackpackType;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.apiculture.items.BeeFrameType;
import dragonshoard.forestry.apiculture.items.BeeMiscItems;
import dragonshoard.forestry.apiculture.items.EnumHoneyDrop;
import dragonshoard.forestry.apiculture.items.ItemArmorApiarist;
import dragonshoard.forestry.apiculture.items.ItemBeeDictionary;
import dragonshoard.forestry.apiculture.items.ItemBeeGE;
import dragonshoard.forestry.apiculture.items.ItemHabitatLocator;
import dragonshoard.forestry.apiculture.items.ItemHiveFrame;
import dragonshoard.forestry.apiculture.items.ItemHoneyComb;
import dragonshoard.forestry.apiculture.items.ItemImprinter;
import dragonshoard.forestry.apiculture.items.ItemIndustrialHiveFrame;
import dragonshoard.forestry.apiculture.items.ItemPollenCluster;
import dragonshoard.forestry.apiculture.items.ItemPropolis;
import dragonshoard.forestry.apiculture.items.ItemSmoker;
import dragonshoard.forestry.apiculture.items.ItemWaxCast;
import dragonshoard.forestry.arboriculture.items.ItemArboristDatabase;
import dragonshoard.forestry.arboriculture.items.ItemGermlingGE;
import dragonshoard.forestry.arboriculture.items.ItemGrafter;

import dragonshoard.forestry.book.items.ItemForesterBook;

import dragonshoard.forestry.botany.items.BotanyItems;
import dragonshoard.forestry.botany.items.CeramicItems;
import dragonshoard.forestry.botany.items.ItemCeramic;
import dragonshoard.forestry.botany.items.ItemCeramicBrick;
import dragonshoard.forestry.botany.items.ItemClay;
import dragonshoard.forestry.botany.items.ItemPigment;
import dragonshoard.forestry.botany.items.ItemSoilMeter;
import dragonshoard.forestry.botany.items.ItemStainedGlass;
import dragonshoard.forestry.botany.items.ItemTrowel;
import dragonshoard.forestry.design.items.ItemDesign;
import dragonshoard.forestry.design.items.ItemHammer;
import dragonshoard.forestry.botany.items.ItemDatabaseBotany;
import dragonshoard.forestry.botany.items.ItemInsulatedTube;

import dragonshoard.forestry.climatology.items.ItemHabitatScreen;

import dragonshoard.forestry.core.items.ItemForestryFood;
import dragonshoard.forestry.core.circuits.ItemCircuitBoard;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.genetics.ItemResearchNote;
import dragonshoard.forestry.core.items.EnumContainerType;
import dragonshoard.forestry.core.items.ItemAlyzer;
import dragonshoard.forestry.core.items.ItemArmorNaturalist;
import dragonshoard.forestry.core.items.ItemAssemblyKit;
import dragonshoard.forestry.core.items.ItemCraftingMaterial;
import dragonshoard.forestry.core.items.ItemElectronTube;
import dragonshoard.forestry.core.items.ItemFertilizer;
import dragonshoard.forestry.core.items.ItemFieldKit;
import dragonshoard.forestry.core.items.ItemFluidContainerForestry;
import dragonshoard.forestry.core.items.ItemForestry;
import dragonshoard.forestry.core.items.ItemForestryTool;
import dragonshoard.forestry.core.items.ItemFruit;
import dragonshoard.forestry.core.items.ItemGenesis;
import dragonshoard.forestry.core.items.ItemMisc;
import dragonshoard.forestry.core.items.ItemOverlay;
import dragonshoard.forestry.core.items.ItemPipette;
import dragonshoard.forestry.core.items.ItemScoop;
import dragonshoard.forestry.core.items.ItemSolderingIron;
import dragonshoard.forestry.core.items.ItemWrench;
import dragonshoard.forestry.factory.items.FactoryItems;
import dragonshoard.forestry.farming.items.ItemHops;
import dragonshoard.forestry.food.items.ItemAmbrosia;
import dragonshoard.forestry.food.items.ItemDrink;
import dragonshoard.forestry.lepidopterology.items.ItemButterflyGE;
import dragonshoard.forestry.lepidopterology.items.ItemMothDatabase;

import dragonshoard.forestry.storage.items.ItemCrated;


public final class ItemRegistration {

	public static final String MOD_ID = Constants.MOD_ID;

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    

    /* Fertilizer */

    public static final RegistryObject<Item> COMPOST =
            register("fertilizer_bio", ItemForestry::new);

    public static final RegistryObject<Item> FERTILIZER_COMPOUND =
            register("fertilizer_compound", ItemFertilizer::new);
    
    /* Food */

    public static final RegistryObject<ItemForestryFood> HONEYED_SLICE =
            register("honeyed_slice",
                    () -> new ItemForestryFood(8, 0.6F));

    public static final RegistryObject<ItemForestryFood> AMBROSIA =
            register("ambrosia", ItemAmbrosia::new);

    public static final RegistryObject<ItemForestryFood> HONEY_POT =
            register("honey_pot",
                    () -> new ItemForestryFood(2, 0.2F).setIsDrink());
    
    public static final RegistryObject<ItemDrink> DRINK =
            register("drink", ItemDrink::new);
    
    /* Forestry Book */

    public static final RegistryObject<ItemForesterBook> BOOK_FORESTER =
            register("book_forester", ItemForesterBook::new);

    /* Gems and research */

    public static final RegistryObject<Item> APATITE =
            register("apatite", ItemForestry::new);

    public static final RegistryObject<Item> RESEARCH_NOTE =
            register("research_note", ItemResearchNote::new);

    public static final RegistryObject<Item> PORTABLE_ALYZER =
            register("portable_alyzer", ItemAlyzer::new);

    /* Metals */

    public static final RegistryObject<Item> INGOT_COPPER =
            register("ingot_copper", ItemForestry::new);

    public static final RegistryObject<Item> INGOT_TIN =
            register("ingot_tin", ItemForestry::new);

    public static final RegistryObject<Item> INGOT_BRONZE =
            register("ingot_bronze", ItemForestry::new);

    /* Tools */

    public static final RegistryObject<Item> WRENCH =
            register("wrench", ItemWrench::new);

    public static final RegistryObject<Item> PIPETTE =
            register("pipette", ItemPipette::new);

    public static final RegistryObject<Item> SOLDERING_IRON =
            register("soldering_iron", ItemSolderingIron::new);
    
    public static final RegistryObject<Item> FIELD_KIT =
            register("field_kit", ItemFieldKit::new);
    
    public static final RegistryObject<Item> GENESIS =
            register("genesis", ItemGenesis::new);
    
    public static final RegistryObject<ItemArboristDatabase> ARBORIST_DATABASE =
            register("arborist_database", ItemArboristDatabase::new);

    /* Machine casings */

    public static final RegistryObject<Item> STURDY_CASING =
            register("sturdy_machine", ItemForestry::new);

    public static final RegistryObject<Item> HARDENED_CASING =
            register("hardened_machine", ItemForestry::new);

    public static final RegistryObject<Item> IMPREGNATED_CASING =
            register("impregnated_casing", ItemForestry::new);

    public static final RegistryObject<Item> FLEXIBLE_CASING =
            register("flexible_casing", ItemForestry::new);

    /* Crafting materials */

    public static final RegistryObject<Item> CRAFTING_MATERIAL =
            register("crafting_material", ItemCraftingMaterial::new);

    public static final RegistryObject<Item> NATURALIST_HELMET =
            register("naturalist_helmet", ItemArmorNaturalist::new);

    /* Peat and ash */

    public static final RegistryObject<Item> PEAT =
            register("peat", () -> new BurnableForestryItem(2000));

    public static final RegistryObject<Item> ASH =
            register("ash", ItemForestry::new);

    public static final RegistryObject<Item> BITUMINOUS_PEAT =
            register("bituminous_peat", () -> new BurnableForestryItem(4200));

    /* Gears */

    public static final RegistryObject<Item> GEAR_BRONZE =
            register("gear_bronze", ItemForestry::new);

    public static final RegistryObject<Item> GEAR_COPPER =
            register("gear_copper", ItemForestry::new);

    public static final RegistryObject<Item> GEAR_TIN =
            register("gear_tin", ItemForestry::new);

    /* Electronics */

    public static final RegistryObject<Item> CIRCUIT_BOARDS =
            register("chipsets", ItemCircuitBoard::new);

    public static final RegistryObject<Item> THERMIONIC_TUBES =
            register("thermionic_tubes", ItemElectronTube::new);

    /* Packaging and carpenter materials */

    public static final RegistryObject<Item> CARTON =
            register("carton", ItemForestry::new);

    public static final RegistryObject<Item> IMPREGNATED_STICK =
            register("oak_stick", ItemForestry::new);

    public static final RegistryObject<Item> WOOD_PULP =
            register("wood_pulp", ItemForestry::new);
    
    public static final RegistryObject<ItemMisc> FACTORY_MISC =
            register("factory_misc",
                    () -> new ItemMisc(
                            FactoryItems.values(),
                            "factory_misc"
                    ));

    /* Bronze tools and repair materials */

    public static final RegistryObject<Item> BROKEN_BRONZE_PICKAXE =
            register("broken_bronze_pickaxe", ItemForestry::new);

    public static final RegistryObject<Item> BROKEN_BRONZE_SHOVEL =
            register("broken_bronze_shovel", ItemForestry::new);

    public static final RegistryObject<Item> BRONZE_PICKAXE =
            register("bronze_pickaxe", () ->
                    new ItemForestryTool(
                            new ItemStack(BROKEN_BRONZE_PICKAXE.get())));

    public static final RegistryObject<Item> BRONZE_SHOVEL =
            register("bronze_shovel", () ->
                    new ItemForestryTool(
                            new ItemStack(BROKEN_BRONZE_SHOVEL.get())));

    public static final RegistryObject<Item> KIT_SHOVEL =
            register("kit_shovel", () ->
                    new ItemAssemblyKit(
                            new ItemStack(BRONZE_SHOVEL.get())));

    public static final RegistryObject<Item> KIT_PICKAXE =
            register("kit_pickaxe", () ->
                    new ItemAssemblyKit(
                            new ItemStack(BRONZE_PICKAXE.get())));

    /* Moistener resources */

    public static final RegistryObject<Item> MOULDY_WHEAT =
            register("mouldy_wheat", ItemForestry::new);

    public static final RegistryObject<Item> DECAYING_WHEAT =
            register("decaying_wheat", ItemForestry::new);

    public static final RegistryObject<Item> MULCH =
            register("mulch", ItemForestry::new);

    /* Rainmaker resources */

    public static final RegistryObject<Item> IODINE_CAPSULE =
            register("iodine_capsule", ItemForestry::new);

    public static final RegistryObject<Item> PHOSPHOR =
            register("phosphor", ItemForestry::new);

    /* Apiculture resources */

    public static final RegistryObject<Item> BEESWAX =
            register("beeswax", ItemForestry::new);

    public static final RegistryObject<Item> REFRACTORY_WAX =
            register("refractory_wax", ItemForestry::new);
    
    /* Apiculture: Bees */

    public static final RegistryObject<Item> BEE_QUEEN_GE =
            register("bee_queen_ge",
                    () -> new ItemBeeGE(EnumBeeType.QUEEN));

    public static final RegistryObject<Item> BEE_DRONE_GE =
            register("bee_drone_ge",
                    () -> new ItemBeeGE(EnumBeeType.DRONE));

    public static final RegistryObject<Item> BEE_PRINCESS_GE =
            register("bee_princess_ge",
                    () -> new ItemBeeGE(EnumBeeType.PRINCESS));

    public static final RegistryObject<Item> BEE_LARVAE_GE =
            register("bee_larvae_ge",
                    () -> new ItemBeeGE(EnumBeeType.LARVAE));

    /* Apiculture: Equipment */

    public static final RegistryObject<Item> HABITAT_LOCATOR =
            register("habitat_locator", ItemHabitatLocator::new);

    public static final RegistryObject<Item> IMPRINTER =
            register("imprinter", ItemImprinter::new);
    
    public static final RegistryObject<Item> BEE_DICTIONARY =
            register("bee_dictionary", ItemBeeDictionary::new);


    /* Apiculture: Frames */

    public static final RegistryObject<Item> FRAME_UNTREATED =
            register("frame_untreated",
                    () -> new ItemHiveFrame(80, 0.9F));

    public static final RegistryObject<Item> FRAME_IMPREGNATED =
            register("frame_impregnated",
                    () -> new ItemHiveFrame(240, 0.4F));

    public static final RegistryObject<Item> FRAME_PROVEN =
            register("frame_proven",
                    () -> new ItemHiveFrame(720, 0.3F));
    
    public static final RegistryObject<Item> FRAME_COCOA =
            register("frame_cocoa",
                    () -> new ItemHiveFrame(BeeFrameType.COCOA));

    public static final RegistryObject<Item> FRAME_CAGE =
            register("frame_cage",
                    () -> new ItemHiveFrame(BeeFrameType.CAGE));

    public static final RegistryObject<Item> FRAME_SOUL =
            register("frame_soul",
                    () -> new ItemHiveFrame(BeeFrameType.SOUL));

    public static final RegistryObject<Item> FRAME_CLAY =
            register("frame_clay",
                    () -> new ItemHiveFrame(BeeFrameType.CLAY));
    public static final RegistryObject<Item> FRAME_INDUSTRIAL =
            register("frame_industrial", ItemIndustrialHiveFrame::new);

    /* Apiculture: Resources */

    public static final RegistryObject<Item> HONEY_DROP =
            register("honey_drop",
                    () -> new ItemOverlay(EnumHoneyDrop.VALUES));
    
    public static final RegistryObject<ItemMisc> BEE_MISC =
            register("misc_products",
                    () -> new ItemMisc(BeeMiscItems.values()));

    public static final RegistryObject<ItemPollenCluster> POLLEN =
            register("pollen", ItemPollenCluster::new);

    public static final RegistryObject<Item> PROPOLIS =
            register("propolis", ItemPropolis::new);

    public static final RegistryObject<Item> HONEYDEW =
            register("honeydew", ItemForestry::new);

    public static final RegistryObject<Item> ROYAL_JELLY =
            register("royal_jelly", ItemForestry::new);

    public static final RegistryObject<Item> WAX_CAST =
            register("wax_cast", ItemWaxCast::new);

    public static final RegistryObject<ItemHoneyComb> BEE_COMBS =
            register("bee_combs", ItemHoneyComb::new);

    /* Apiculture: Armor */

    public static final RegistryObject<Item> APIARIST_HELMET =
            register("apiarist_helmet",
                    () -> new ItemArmorApiarist(EquipmentSlot.HEAD));

    public static final RegistryObject<Item> APIARIST_CHEST =
            register("apiarist_chest",
                    () -> new ItemArmorApiarist(EquipmentSlot.CHEST));

    public static final RegistryObject<Item> APIARIST_LEGS =
            register("apiarist_legs",
                    () -> new ItemArmorApiarist(EquipmentSlot.LEGS));

    public static final RegistryObject<Item> APIARIST_BOOTS =
            register("apiarist_boots",
                    () -> new ItemArmorApiarist(EquipmentSlot.FEET));
    /* Arboriculture: Germlings */

    public static final RegistryObject<ItemGermlingGE> SAPLING =
            register("sapling",
                    () -> new ItemGermlingGE(EnumGermlingType.SAPLING));

    public static final RegistryObject<ItemGermlingGE> POLLEN_FERTILE =
            register("pollen_fertile",
                    () -> new ItemGermlingGE(EnumGermlingType.POLLEN));

    /* Arboriculture: Tools */

    public static final RegistryObject<ItemGrafter> GRAFTER =
            register("grafter", () -> new ItemGrafter(9));

    public static final RegistryObject<ItemGrafter> GRAFTER_PROVEN =
            register("grafter_proven", () -> new ItemGrafter(149));
    
    

    /* Apiculture: Tools */

    public static final RegistryObject<Item> SCOOP =
            register("scoop", ItemScoop::new);

    public static final RegistryObject<Item> SMOKER =
            register("smoker", ItemSmoker::new);

    /* Fruit variants */

    public static final RegistryObject<Item> FRUITS =
            register("fruits", ItemFruit::new);
    
    public static final RegistryObject<ItemHabitatScreen> HABITAT_SCREEN =
            register("habitat_screen", ItemHabitatScreen::new);
    
    /* Lepidopterology: Butterfly genetics */

    public static final RegistryObject<ItemButterflyGE> BUTTERFLY_GE =
            register("butterfly_ge",
                    () -> new ItemButterflyGE(EnumFlutterType.BUTTERFLY));

    public static final RegistryObject<ItemButterflyGE> SERUM_GE =
            register("serum_ge",
                    () -> new ItemButterflyGE(EnumFlutterType.SERUM));

    public static final RegistryObject<ItemButterflyGE> CATERPILLAR_GE =
            register("caterpillar_ge",
                    () -> new ItemButterflyGE(EnumFlutterType.CATERPILLAR));

    public static final RegistryObject<ItemButterflyGE> COCOON_GE =
            register("cocoon_ge",
                    () -> new ItemButterflyGE(EnumFlutterType.COCOON));
    
    public static final RegistryObject<ItemMothDatabase>
    LEPIDOPTERIST_DATABASE =
    register("lepi_database", ItemMothDatabase::new);
    
    /* Botany: Ceramic */

    public static final RegistryObject<ItemCeramic> BOTANY_CERAMIC =
            register("ceramic",
                    () -> new ItemCeramic(
                    		BlockRegistration.BOTANY_CERAMIC.get()));

    public static final RegistryObject<ItemDesign> BOTANY_CERAMIC_PATTERN =
            register("ceramic_pattern",
                    () -> new ItemDesign(
                    		BlockRegistration.BOTANY_CERAMIC_PATTERN.get()));

    public static final RegistryObject<ItemStainedGlass> BOTANY_STAINED_GLASS =
            register("stained",
                    () -> new ItemStainedGlass(
                    		BlockRegistration.BOTANY_STAINED_GLASS.get()));

    public static final RegistryObject<ItemCeramicBrick> BOTANY_CERAMIC_BRICK =
            register("ceramic_brick",
                    () -> new ItemCeramicBrick(
                    		BlockRegistration.BOTANY_CERAMIC_BRICK.get()));

    /* Botany: Ceramic Materials */

    public static final RegistryObject<ItemClay> BOTANY_CLAY =
            register("clay", ItemClay::new);

    public static final RegistryObject<ItemPigment> BOTANY_PIGMENT =
            register("pigment", ItemPigment::new);

    public static final RegistryObject<ItemMisc> BOTANY_CERAMIC_MISC =
            register("misc_ceramic",
                    () -> new ItemMisc(
                            CeramicItems.values(),
                            "misc_ceramic"));
    
    public static final RegistryObject<ItemDatabaseBotany> BOTANY_DATABASE =
            register("botany_database", ItemDatabaseBotany::new);
    
    public static final RegistryObject<ItemSoilMeter> BOTANY_SOIL_METER =
            register("soil_meter", ItemSoilMeter::new);
    
    /* Botany: Gardening Tools */

    public static final RegistryObject<ItemTrowel> BOTANY_TROWEL_WOOD =
            register("trowel_wood",
                    () -> new ItemTrowel(Tiers.WOOD, "wood"));

    public static final RegistryObject<ItemTrowel> BOTANY_TROWEL_STONE =
            register("trowel_stone",
                    () -> new ItemTrowel(Tiers.STONE, "stone"));

    public static final RegistryObject<ItemTrowel> BOTANY_TROWEL_IRON =
            register("trowel_iron",
                    () -> new ItemTrowel(Tiers.IRON, "iron"));

    public static final RegistryObject<ItemTrowel> BOTANY_TROWEL_DIAMOND =
            register("trowel_diamond",
                    () -> new ItemTrowel(Tiers.DIAMOND, "diamond"));

    public static final RegistryObject<ItemTrowel> BOTANY_TROWEL_GOLD =
            register("trowel_gold",
                    () -> new ItemTrowel(Tiers.GOLD, "gold"));
    
    public static final RegistryObject<ItemMisc> BOTANY_GARDENING_MISC =
            register("botany_misc",
                    () -> new ItemMisc(
                            BotanyItems.values(),
                            "botany_misc"));
    
    /* Botany: Farming */

    public static final RegistryObject<ItemInsulatedTube> BOTANY_INSULATED_TUBE =
            register("insulated_tube", ItemInsulatedTube::new);
    
    /* Carpentry */

    public static final RegistryObject<ItemDesign> CARPENTRY =
            register("carpentry",
                    () -> new ItemDesign(BlockRegistration.CARPENTRY.get()));

    public static final RegistryObject<ItemDesign> CARPENTRY_PANEL =
            register("carpentry_panel",
                    () -> new ItemDesign(BlockRegistration.CARPENTRY_PANEL.get()));

    public static final RegistryObject<ItemDesign> STAINED_GLASS =
            register("stained_glass",
                    () -> new ItemDesign(BlockRegistration.STAINED_GLASS.get()));
    
    public static final RegistryObject<ItemHops> HOPS =
            register("hops",
                    () -> new ItemHops(BlockRegistration.HOPS.get()));
    
    public static final RegistryObject<ItemHammer> CARPENTRY_HAMMER =
            register("hammer", () -> new ItemHammer(false));

    public static final RegistryObject<ItemHammer> DURABLE_CARPENTRY_HAMMER =
            register("durable_hammer", () -> new ItemHammer(true));

    private ItemRegistration() {
    }

    /**
     * Registers an item in Forestry's central item registry.
     */
    public static <T extends Item> RegistryObject<T> register(
            String name,
            Supplier<? extends T> factory) {
        return ITEMS.register(name, factory);
    }

    /**
     * Attaches Forestry's item registry to the mod event bus.
     */
    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    /**
     * Peat fuel items.
     *
     * The burn value is consumed by the Forge fuel registration event.
     */
    public static final class BurnableForestryItem extends ItemForestry {

        private final int burnTime;

        public BurnableForestryItem(int burnTime) {
            super(new Item.Properties());
            this.burnTime = burnTime;
        }

        public int getBurnTime() {
            return burnTime;
        }
    }

    /* Storage: Backpacks */

    @Nullable
    public static RegistryObject<Item> APIARIST_BACKPACK;

    @Nullable
    public static RegistryObject<Item> LEPIDOPTERIST_BACKPACK;

    public static final RegistryObject<Item> MINER_BACKPACK =
            registerBackpack(BackpackManager.MINER_UID, EnumBackpackType.NORMAL, "miner_bag");

    public static final RegistryObject<Item> MINER_BACKPACK_T2 =
            registerBackpack(BackpackManager.MINER_UID, EnumBackpackType.WOVEN, "miner_bag_t2");

    public static final RegistryObject<Item> DIGGER_BACKPACK =
            registerBackpack(BackpackManager.DIGGER_UID, EnumBackpackType.NORMAL, "digger_bag");

    public static final RegistryObject<Item> DIGGER_BACKPACK_T2 =
            registerBackpack(BackpackManager.DIGGER_UID, EnumBackpackType.WOVEN, "digger_bag_t2");

    public static final RegistryObject<Item> FORESTER_BACKPACK =
            registerBackpack(BackpackManager.FORESTER_UID, EnumBackpackType.NORMAL, "forester_bag");

    public static final RegistryObject<Item> FORESTER_BACKPACK_T2 =
            registerBackpack(BackpackManager.FORESTER_UID, EnumBackpackType.WOVEN, "forester_bag_t2");

    public static final RegistryObject<Item> HUNTER_BACKPACK =
            registerBackpack(BackpackManager.HUNTER_UID, EnumBackpackType.NORMAL, "hunter_bag");

    public static final RegistryObject<Item> HUNTER_BACKPACK_T2 =
            registerBackpack(BackpackManager.HUNTER_UID, EnumBackpackType.WOVEN, "hunter_bag_t2");

    public static final RegistryObject<Item> ADVENTURER_BACKPACK =
            registerBackpack(BackpackManager.ADVENTURER_UID, EnumBackpackType.NORMAL, "adventurer_bag");

    public static final RegistryObject<Item> ADVENTURER_BACKPACK_T2 =
            registerBackpack(BackpackManager.ADVENTURER_UID, EnumBackpackType.WOVEN, "adventurer_bag_t2");

    public static final RegistryObject<Item> BUILDER_BACKPACK =
            registerBackpack(BackpackManager.BUILDER_UID, EnumBackpackType.NORMAL, "builder_bag");

    public static final RegistryObject<Item> BUILDER_BACKPACK_T2 =
            registerBackpack(BackpackManager.BUILDER_UID, EnumBackpackType.WOVEN, "builder_bag_t2");

    private static RegistryObject<Item> registerBackpack(
            String backpackUid,
            EnumBackpackType type,
            String registryName) {

        return register(registryName, () ->
                BackpackManager.backpackInterface.createBackpack(backpackUid, type));
    }
    
    /* Storage: Crates */

    public static final RegistryObject<ItemCrated> CRATE =
            register("crate", () -> new ItemCrated(ItemStack.EMPTY, null));
    
    /* Fluid containers */

    /* Fluid containers */

    public static final RegistryObject<ItemFluidContainerForestry> GLASS =
            registerContainer("glass", EnumContainerType.GLASS);

    public static final RegistryObject<ItemFluidContainerForestry> CYLINDER =
            registerContainer("cylinder", EnumContainerType.CYLINDER);

    public static final RegistryObject<ItemFluidContainerForestry> CAN =
            registerContainer("can", EnumContainerType.CAN);

    public static final RegistryObject<ItemFluidContainerForestry> CAPSULE =
            registerContainer("capsule", EnumContainerType.CAPSULE);

    public static final RegistryObject<ItemFluidContainerForestry> REFRACTORY =
            registerContainer("refractory", EnumContainerType.REFRACTORY);

    private static RegistryObject<ItemFluidContainerForestry> registerContainer(
            String name,
            EnumContainerType type) {

        return register(name, () -> {
            ItemFluidContainerForestry item =
                    new ItemFluidContainerForestry(type);

            type.setItem(item);

            return item;
        });
    }
    

}