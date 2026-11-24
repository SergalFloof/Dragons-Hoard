
package dragonshoard.forestry.storage;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.api.storage.BackpackManager;
import dragonshoard.forestry.api.storage.IBackpackDefinition;
import dragonshoard.forestry.api.storage.IBackpackFilterConfigurable;
import dragonshoard.forestry.api.storage.StorageManager;
import dragonshoard.forestry.core.IPickupHandler;
import dragonshoard.forestry.core.IResupplyHandler;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.recipes.RecipeUtil;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.BACKPACKS,
        name = "Backpack",
        author = "SirSengir",
        url = Constants.URL,
        unlocalizedDescription = "for.module.backpacks.description",
        lootTable = "storage"
)
public class ModuleBackpacks extends BlankForestryModule {

    private static final List<String> FORESTRY_BACKPACK_UIDS = Arrays.asList(
            BackpackManager.MINER_UID,
            BackpackManager.DIGGER_UID,
            BackpackManager.FORESTER_UID,
            BackpackManager.HUNTER_UID,
            BackpackManager.ADVENTURER_UID,
            BackpackManager.BUILDER_UID
    );

    @Override
    public void setupAPI() {
        StorageManager.crateRegistry = new CrateRegistry();
        BackpackManager.backpackInterface = new BackpackInterface();

        BackpackDefinition definition;

        if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            Predicate<ItemStack> filter =
                    BackpackManager.backpackInterface
                            .createNaturalistBackpackFilter("rootBees");

            definition = new BackpackDefinition(
                    new Color(0xc4923d),
                    Color.WHITE,
                    filter
            );

            BackpackManager.backpackInterface.registerBackpackDefinition(
                    "apiarist",
                    definition
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY)) {
            Predicate<ItemStack> filter =
                    BackpackManager.backpackInterface
                            .createNaturalistBackpackFilter("rootButterflies");

            definition = new BackpackDefinition(
                    new Color(0x995b31),
                    Color.WHITE,
                    filter
            );

            BackpackManager.backpackInterface.registerBackpackDefinition(
                    "lepidopterist",
                    definition
            );
        }

        registerBackpackDefinition(
                BackpackManager.MINER_UID,
                0x36187d
        );

        registerBackpackDefinition(
                BackpackManager.DIGGER_UID,
                0x363cc5
        );

        registerBackpackDefinition(
                BackpackManager.FORESTER_UID,
                0x347427
        );

        registerBackpackDefinition(
                BackpackManager.HUNTER_UID,
                0x412215
        );

        registerBackpackDefinition(
                BackpackManager.ADVENTURER_UID,
                0x7fb8c2
        );

        registerBackpackDefinition(
                BackpackManager.BUILDER_UID,
                0xdd3a3a
        );
    }
    
    @Override
    public void registerItemsAndBlocks() {
        if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            ItemRegistration.APIARIST_BACKPACK =
                    ItemRegistration.register("apiarist_bag", () ->
                            BackpackManager.backpackInterface.createNaturalistBackpack(
                                    "apiarist",
                                    BeeManager.beeRoot
                            ));
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY)) {
            ItemRegistration.LEPIDOPTERIST_BACKPACK =
                    ItemRegistration.register("lepidopterist_bag", () ->
                            BackpackManager.backpackInterface.createNaturalistBackpack(
                                    "lepidopterist",
                                    ButterflyManager.butterflyRoot
                            ));
        }
    }

    private static void registerBackpackDefinition(
            String uid,
            int primaryColor
    ) {
        BackpackDefinition definition = new BackpackDefinition(
                new Color(primaryColor),
                Color.WHITE
        );

        BackpackManager.backpackInterface.registerBackpackDefinition(
                uid,
                definition
        );
    }

    @Override
    public void postInit() {
        initializeBackpackFilters();
    }

    /**
     * Initializes the default filters for Forestry backpacks.
     *
     * Configurable item and tag lists are loaded separately from the common
     * Forge configuration.
     */
    private void initializeBackpackFilters() {
        BackpackInterface backpackInterface =
                (BackpackInterface) BackpackManager.backpackInterface;

        for (String backpackUid : FORESTRY_BACKPACK_UIDS) {
            IBackpackDefinition definition =
                    backpackInterface.getBackpackDefinition(backpackUid);

            if (definition == null) {
                continue;
            }

            Predicate<ItemStack> filter = definition.getFilter();

            if (filter instanceof IBackpackFilterConfigurable configurable) {
                configurable.clear();
            }
        }

        registerDefaultAcceptedItems(backpackInterface);
    }

    private void registerDefaultAcceptedItems(
            BackpackInterface backpackInterface
    ) {
        // Miner
        addAcceptedItems(
                backpackInterface,
                BackpackManager.MINER_UID,
                new ItemStack(Blocks.COAL_ORE),
                new ItemStack(Items.COAL),
                ModuleCore.getItems().bronzePickaxe.getItemStack(),
                ModuleCore.getItems().kitPickaxe.getItemStack(),
                ModuleCore.getItems().brokenBronzePickaxe.getItemStack()
        );

        // Digger
        addAcceptedItems(
                backpackInterface,
                BackpackManager.DIGGER_UID,
                new ItemStack(Blocks.DIRT),
                new ItemStack(Items.FLINT),
                new ItemStack(Items.CLAY_BALL),
                new ItemStack(Items.SNOWBALL),
                new ItemStack(Blocks.SOUL_SAND),
                new ItemStack(Blocks.CLAY),
                new ItemStack(Blocks.SNOW),
                ModuleCore.getItems().bronzeShovel.getItemStack(),
                ModuleCore.getItems().kitShovel.getItemStack(),
                ModuleCore.getItems().brokenBronzeShovel.getItemStack()
        );

        // Forester
        addAcceptedItems(
                backpackInterface,
                BackpackManager.FORESTER_UID,
                new ItemStack(Blocks.RED_MUSHROOM),
                new ItemStack(Blocks.BROWN_MUSHROOM),
                new ItemStack(Blocks.PUMPKIN),
                new ItemStack(Blocks.MELON),
                new ItemStack(Items.GOLDEN_APPLE),
                new ItemStack(Items.NETHER_WART),
                new ItemStack(Items.WHEAT_SEEDS),
                new ItemStack(Items.PUMPKIN_SEEDS),
                new ItemStack(Items.MELON_SEEDS),
                new ItemStack(Items.BEETROOT_SEEDS),
                new ItemStack(Items.BEETROOT),
                new ItemStack(Items.CHORUS_FRUIT),
                new ItemStack(Blocks.CHORUS_PLANT),
                new ItemStack(Items.APPLE)
        );

        // Hunter
        addAcceptedItems(
                backpackInterface,
                BackpackManager.HUNTER_UID,
                new ItemStack(Items.BLAZE_POWDER),
                new ItemStack(Items.BLAZE_ROD),
                new ItemStack(Items.ROTTEN_FLESH),
                new ItemStack(Items.GHAST_TEAR),
                new ItemStack(Items.GOLD_NUGGET),
                new ItemStack(Items.ARROW),
                new ItemStack(Items.SPECTRAL_ARROW),
                new ItemStack(Items.TIPPED_ARROW),
                new ItemStack(Items.PORKCHOP),
                new ItemStack(Items.COOKED_PORKCHOP),
                new ItemStack(Items.BEEF),
                new ItemStack(Items.COOKED_BEEF),
                new ItemStack(Items.CHICKEN),
                new ItemStack(Items.COOKED_CHICKEN),
                new ItemStack(Items.MUTTON),
                new ItemStack(Items.COOKED_MUTTON),
                new ItemStack(Items.RABBIT),
                new ItemStack(Items.COOKED_RABBIT),
                new ItemStack(Items.RABBIT_FOOT),
                new ItemStack(Items.RABBIT_HIDE),
                new ItemStack(Items.SPIDER_EYE),
                new ItemStack(Items.FERMENTED_SPIDER_EYE),
                new ItemStack(Items.HAY_BLOCK),
                new ItemStack(Items.ENDER_EYE),
                new ItemStack(Items.MAGMA_CREAM),
                new ItemStack(Items.GLISTERING_MELON_SLICE),
                new ItemStack(Items.LEAD),
                new ItemStack(Items.FISHING_ROD),
                new ItemStack(Items.NAME_TAG),
                new ItemStack(Items.SADDLE),
                new ItemStack(Items.DIAMOND_HORSE_ARMOR),
                new ItemStack(Items.GOLDEN_HORSE_ARMOR),
                new ItemStack(Items.IRON_HORSE_ARMOR)
        );

        // Builder
        addAcceptedItems(
                backpackInterface,
                BackpackManager.BUILDER_UID,
                new ItemStack(Blocks.REDSTONE_TORCH),
                new ItemStack(Blocks.REDSTONE_LAMP),
                new ItemStack(Blocks.SEA_LANTERN),
                new ItemStack(Blocks.END_ROD),
                new ItemStack(Blocks.BRICKS),
                new ItemStack(Blocks.CLAY),
                new ItemStack(Blocks.PACKED_ICE),
                new ItemStack(Blocks.NETHER_BRICKS),
                new ItemStack(Blocks.NETHER_BRICK_FENCE),
                new ItemStack(Blocks.CRAFTING_TABLE),
                new ItemStack(Blocks.FURNACE),
                new ItemStack(Blocks.LEVER),
                new ItemStack(Blocks.DISPENSER),
                new ItemStack(Blocks.DROPPER),
                new ItemStack(Blocks.LADDER),
                new ItemStack(Blocks.IRON_BARS),
                new ItemStack(Blocks.QUARTZ_BLOCK),
                new ItemStack(Blocks.QUARTZ_STAIRS),
                new ItemStack(Blocks.SANDSTONE_STAIRS),
                new ItemStack(Blocks.RED_SANDSTONE_STAIRS),
                new ItemStack(Blocks.STONE_BUTTON),
                new ItemStack(Blocks.OAK_BUTTON),
                new ItemStack(Blocks.PURPUR_BLOCK),
                new ItemStack(Blocks.PURPUR_PILLAR),
                new ItemStack(Blocks.PURPUR_STAIRS),
                new ItemStack(Blocks.PURPUR_SLAB),
                new ItemStack(Blocks.END_STONE_BRICKS),
                new ItemStack(Blocks.IRON_TRAPDOOR),
                new ItemStack(Blocks.STONE_PRESSURE_PLATE),
                new ItemStack(Blocks.OAK_PRESSURE_PLATE),
                new ItemStack(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE),
                new ItemStack(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE),
                new ItemStack(Items.ITEM_FRAME),
                new ItemStack(Items.ACACIA_DOOR),
                new ItemStack(Items.BIRCH_DOOR),
                new ItemStack(Items.DARK_OAK_DOOR),
                new ItemStack(Items.IRON_DOOR),
                new ItemStack(Items.JUNGLE_DOOR),
                new ItemStack(Items.OAK_DOOR),
                new ItemStack(Items.SPRUCE_DOOR)
        );

        // Include items added through the Forestry backpack API.
        backpackInterface.getBackpackAcceptedItems().forEach(
                (uid, itemStrings) -> {
                    IBackpackDefinition definition =
                            backpackInterface.getBackpackDefinition(uid);

                    if (definition == null) {
                        return;
                    }

                    Predicate<ItemStack> filter = definition.getFilter();

                    if (filter instanceof IBackpackFilterConfigurable configurable) {
                        for (String itemString : itemStrings) {
                            for (ItemStack stack :
                                    ItemStackUtil.parseItemStackStrings(
                                            new String[] {itemString},
                                            0
                                    )) {
                                configurable.acceptItem(stack);
                            }
                        }
                    }
                }
        );
    }

    private static void addAcceptedItems(
            BackpackInterface backpackInterface,
            String backpackUid,
            ItemStack... stacks
    ) {
        IBackpackDefinition definition =
                backpackInterface.getBackpackDefinition(backpackUid);

        if (definition == null) {
            return;
        }

        Predicate<ItemStack> filter = definition.getFilter();

        if (filter instanceof IBackpackFilterConfigurable configurable) {
            for (ItemStack stack : stacks) {
                configurable.acceptItem(stack);
            }
        }
    }

    @Override
    public IPickupHandler getPickupHandler() {
        return new PickupHandlerStorage();
    }

    @Override
    public IResupplyHandler getResupplyHandler() {
        return new ResupplyHandler();
    }

    @Override
    public void registerRecipes() {
        Item miner = ItemRegistration.MINER_BACKPACK.get();
        Item digger = ItemRegistration.DIGGER_BACKPACK.get();
        Item forester = ItemRegistration.FORESTER_BACKPACK.get();
        Item hunter = ItemRegistration.HUNTER_BACKPACK.get();
        Item adventurer = ItemRegistration.ADVENTURER_BACKPACK.get();
        Item builder = ItemRegistration.BUILDER_BACKPACK.get();

        if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            addBackpackRecipe(
                    "bee",
                    ItemRegistration.APIARIST_BACKPACK.get(),
                    "stickWood",
                    new ItemStack(BlockRegistration.BEE_CHEST.get())
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY)) {
            addBackpackRecipe(
                    "butterfly",
                    ItemRegistration.LEPIDOPTERIST_BACKPACK.get(),
                    "stickWood",
                    new ItemStack(BlockRegistration.BUTTERFLY_CHEST.get())
            );
        }

        addBackpackRecipe("mining", miner, "ingotIron");
        addBackpackRecipe("digging", digger, "stone");
        addBackpackRecipe("foresting", forester, "logWood");
        addBackpackRecipe("hunting", hunter, Items.FEATHER);
        addBackpackRecipe("adventuring", adventurer, Items.BONE);
        addBackpackRecipe("building", builder, Items.CLAY_BALL);

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)) {
            addT2BackpackRecipe(
                    miner,
                    ItemRegistration.MINER_BACKPACK_T2.get()
            );
            addT2BackpackRecipe(
                    digger,
                    ItemRegistration.DIGGER_BACKPACK_T2.get()
            );
            addT2BackpackRecipe(
                    forester,
                    ItemRegistration.FORESTER_BACKPACK_T2.get()
            );
            addT2BackpackRecipe(
                    hunter,
                    ItemRegistration.HUNTER_BACKPACK_T2.get()
            );
            addT2BackpackRecipe(
                    adventurer,
                    ItemRegistration.ADVENTURER_BACKPACK_T2.get()
            );
            addT2BackpackRecipe(
                    builder,
                    ItemRegistration.BUILDER_BACKPACK_T2.get()
            );
        }
    }

    private static void addBackpackRecipe(
            String recipeName,
            Item backpack,
            Object material
    ) {
        addBackpackRecipe(
                recipeName,
                backpack,
                material,
                "chestWood"
        );
    }

    private static void addBackpackRecipe(
            String recipeName,
            Item backpack,
            Object material,
            Object chest
    ) {
        RecipeUtil.addRecipe(
                "backpack_" + recipeName,
                backpack,
                "X#X",
                "VYV",
                "X#X",
                '#', Blocks.WHITE_WOOL,
                'X', Items.STRING,
                'V', material,
                'Y', chest
        );
    }

    private static void addT2BackpackRecipe(
            Item backpackT1,
            Item backpackT2
    ) {
        ItemStack wovenSilk =
                ModuleCore.getItems().craftingMaterial.getWovenSilk();

        RecipeManagers.carpenterManager.addRecipe(
                200,
                new FluidStack(Fluids.WATER, 1000),
                ItemStack.EMPTY,
                new ItemStack(backpackT2),
                "WXW",
                "WTW",
                "WWW",
                'X', "gemDiamond",
                'W', wovenSilk,
                'T', backpackT1
        );
    }

    @Override
    public void addLootPoolNames(Set<String> lootPoolNames) {
        lootPoolNames.add("forestry_storage_items");
    }
}
