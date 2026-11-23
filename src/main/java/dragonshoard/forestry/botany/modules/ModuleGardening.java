
package dragonshoard.forestry.botany.modules;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import dragonshoard.forestry.api.botany.gardening.EnumAcidity;
import dragonshoard.forestry.api.botany.gardening.EnumFertiliserType;
import dragonshoard.forestry.api.botany.gardening.EnumMoisture;
import dragonshoard.forestry.api.botany.gardening.EnumSoilType;
import dragonshoard.forestry.api.botany.gardening.IBlockSoil;
import dragonshoard.forestry.api.botany.gardening.IGardeningManager;
import dragonshoard.forestry.api.modules.ForestryModule;

import dragonshoard.forestry.botany.Botany;
import dragonshoard.forestry.botany.CreativeTabBotany;
import dragonshoard.forestry.botany.blocks.BlockPlant;
import dragonshoard.forestry.botany.blocks.BlockSoil;
import dragonshoard.forestry.botany.core.BotanyCore;
import dragonshoard.forestry.botany.items.BotanyItems;
import dragonshoard.forestry.botany.items.ItemSoil;
import dragonshoard.forestry.botany.items.ItemSoilMeter;
import dragonshoard.forestry.botany.items.ItemTrowel;
import dragonshoard.forestry.botany.items.ItemWeed;
import dragonshoard.forestry.botany.registration.BotanyBlockRegistration;
import dragonshoard.forestry.botany.registration.BotanyItemRegistration;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.ItemMisc;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;

import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.core.utils.RecipeUtil;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.registration.ItemRegistration;

@ForestryModule(
        moduleID = BotanyModuleUIDs.GARDENING,
        containerID = Constants.BOTANY_MOD_ID,
        name = "Gardening",
        unlocalizedDescription = "botany.module.gardening"
)
public class ModuleGardening extends BlankForestryModule {

    public static BlockPlant plant;

    public static ItemTrowel trowelWood;
    public static ItemTrowel trowelStone;
    public static ItemTrowel trowelIron;
    public static ItemTrowel trowelDiamond;
    public static ItemTrowel trowelGold;

    public static BlockSoil soil;
    public static BlockSoil loam;
    public static BlockSoil flowerbed;
    public static BlockSoil soilNoWeed;
    public static BlockSoil loamNoWeed;
    public static BlockSoil flowerbedNoWeed;

    public static ItemSoilMeter soilMeter;
    public static ItemMisc misc;

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.BOTANY_MOD_ID,
                        BotanyModuleUIDs.CORE
                )
        );
    }


@Override
public void registerItemsAndBlocks() {
    plant = new BlockPlant();

    soil = new BlockSoil(EnumSoilType.SOIL, "soil", false);
    loam = new BlockSoil(EnumSoilType.LOAM, "loam", false);
    flowerbed = new BlockSoil(EnumSoilType.FLOWERBED, "flowerbed", false);

    soilNoWeed = new BlockSoil(EnumSoilType.SOIL, "soil_no_weed", true);
    loamNoWeed = new BlockSoil(EnumSoilType.LOAM, "loam_no_weed", true);
    flowerbedNoWeed = new BlockSoil(
            EnumSoilType.FLOWERBED,
            "flowerbed_no_weed",
            true
    );

    soilMeter = new ItemSoilMeter();

    trowelWood = new ItemTrowel(Tiers.WOOD, "wood");
    trowelStone = new ItemTrowel(Tiers.STONE, "stone");
    trowelIron = new ItemTrowel(Tiers.IRON, "iron");
    trowelDiamond = new ItemTrowel(Tiers.DIAMOND, "diamond");
    trowelGold = new ItemTrowel(Tiers.GOLD, "gold");

    misc = new ItemMisc(
            CreativeTabBotany.INSTANCE,
            BotanyItems.values()
    );

    // Plant block and block item.
    BotanyBlockRegistration.registerBlock(
            "plant",
            plant,
            ItemWeed::new
    );

    // Soil blocks and their block items.
    BotanyBlockRegistration.registerBlock(
            "soil", soil, ItemSoil::new
    );
    BotanyBlockRegistration.registerBlock(
            "loam", loam, ItemSoil::new
    );
    BotanyBlockRegistration.registerBlock(
            "flowerbed", flowerbed, ItemSoil::new
    );

    BotanyBlockRegistration.registerBlock(
            "soil_no_weed", soilNoWeed, ItemSoil::new
    );
    BotanyBlockRegistration.registerBlock(
            "loam_no_weed", loamNoWeed, ItemSoil::new
    );
    BotanyBlockRegistration.registerBlock(
            "flowerbed_no_weed", flowerbedNoWeed, ItemSoil::new
    );

    // Gardening items.
    BotanyItemRegistration.register("soil_meter", soilMeter);

    BotanyItemRegistration.register("trowel_wood", trowelWood);
    BotanyItemRegistration.register("trowel_stone", trowelStone);
    BotanyItemRegistration.register("trowel_iron", trowelIron);
    BotanyItemRegistration.register("trowel_diamond", trowelDiamond);
    BotanyItemRegistration.register("trowel_gold", trowelGold);

    BotanyItemRegistration.register("misc", misc);

    // Keep proxy calls for client-side model registration.
    Botany.proxy.registerBlock(plant, new ItemWeed(plant));

    Botany.proxy.registerBlock(soil, new ItemSoil(soil));
    Botany.proxy.registerBlock(loam, new ItemSoil(loam));
    Botany.proxy.registerBlock(flowerbed, new ItemSoil(flowerbed));

    Botany.proxy.registerBlock(soilNoWeed, new ItemSoil(soilNoWeed));
    Botany.proxy.registerBlock(loamNoWeed, new ItemSoil(loamNoWeed));
    Botany.proxy.registerBlock(
            flowerbedNoWeed,
            new ItemSoil(flowerbedNoWeed)
    );

    Botany.proxy.registerItem(soilMeter);

    Botany.proxy.registerItem(trowelWood);
    Botany.proxy.registerItem(trowelStone);
    Botany.proxy.registerItem(trowelIron);
    Botany.proxy.registerItem(trowelDiamond);
    Botany.proxy.registerItem(trowelGold);

    Botany.proxy.registerItem(misc);
}


    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void doInit() {
        RecipeUtil recipeUtil =
                new RecipeUtil(Constants.BOTANY_MOD_ID);

        IGardeningManager gardening = BotanyCore.getGardening();

        // Trowels

        recipeUtil.addRecipe(
                "trowel_wood",
                trowelWood,
                "d  ", " x ", "  s",
                'd', Blocks.DIRT,
                's', "stickWood",
                'x', "plankWood"
        );

        recipeUtil.addRecipe(
                "trowel_stone",
                trowelStone,
                "d  ", " x ", "  s",
                'd', Blocks.DIRT,
                's', "stickWood",
                'x', "cobblestone"
        );

        recipeUtil.addRecipe(
                "trowel_iron",
                trowelIron,
                "d  ", " x ", "  s",
                'd', Blocks.DIRT,
                's', "stickWood",
                'x', "ingotIron"
        );

        recipeUtil.addRecipe(
                "trowel_gold",
                trowelGold,
                "d  ", " x ", "  s",
                'd', Blocks.DIRT,
                's', "stickWood",
                'x', "ingotGold"
        );

        recipeUtil.addRecipe(
                "trowel_diamond",
                trowelDiamond,
                "d  ", " x ", "  s",
                'd', Blocks.DIRT,
                's', "stickWood",
                'x', "gemDiamond"
        );

        // Soil meter

        recipeUtil.addRecipe(
                "soil_meter",
                soilMeter,
                " gg", " rg", "i  ",
                'g', "ingotGold",
                'r', "dustRedstone",
                'i', "ingotIron"
        );

        // Weed killer

        recipeUtil.addShapelessRecipe(
                "weed_killer",
                BotanyItems.WEEDKILLER.get(4),
                new ItemStack(Items.SPIDER_EYE),
                new ItemStack(Items.WHEAT_SEEDS),
                new ItemStack(Items.WHEAT_SEEDS),
                new ItemStack(Items.WHEAT_SEEDS)
        );

        // Forestry material powders

        recipeUtil.addShapelessRecipe(
                "powder_ash",
                BotanyItems.POWDER_ASH.get(4),
                new ItemStack(ItemRegistration.ASH.get())
        );

        recipeUtil.addShapelessRecipe(
                "powder_mulch",
                BotanyItems.POWDER_MULCH.get(4),
                new ItemStack(ItemRegistration.MULCH.get())
        );

        recipeUtil.addShapelessRecipe(
                "powder_compost",
                BotanyItems.POWDER_COMPOST.get(4),
                new ItemStack(ItemRegistration.COMPOST.get())
        );

        recipeUtil.addShapelessRecipe(
                "powder_fertilizer",
                BotanyItems.POWDER_FERTILISER.get(4),
                new ItemStack(ItemRegistration.FERTILIZER_COMPOUND.get())
        );

        recipeUtil.addShapelessRecipe(
                "powder_pulp",
                BotanyItems.POWDER_PULP.get(4),
                new ItemStack(ItemRegistration.WOOD_PULP.get())
        );

        recipeUtil.addShapelessRecipe(
                "pigment_black",
                BotanyItems.POWDER_SULPHUR.get(4),
                "dustSulphur"
        );

        // Fertiliser registration

        gardening.registerFertiliser(
                EnumFertiliserType.ACID,
                BotanyItems.POWDER_SULPHUR.get(1),
                1
        );

        gardening.registerFertiliser(
                EnumFertiliserType.ACID,
                BotanyItems.POWDER_MULCH.get(1),
                1
        );

        gardening.registerFertiliser(
                EnumFertiliserType.ACID,
                new ItemStack(ItemRegistration.MULCH.get()),
                2
        );

        // Modern replacement for the old OreDictionary "dustSulfur".
        ResourceLocation sulfurTagId =
                ItemStackUtil.getLegacyOreTag("dustSulfur");

        if (sulfurTagId != null) {
            TagKey<Item> sulfurTag = TagKey.create(
                    Registries.ITEM,
                    sulfurTagId
            );

            for (Item sulfurItem : ForgeRegistries.ITEMS.getValues()) {
                ItemStack sulfurStack = new ItemStack(sulfurItem);

                if (sulfurStack.is(sulfurTag)) {
                    gardening.registerFertiliser(
                            EnumFertiliserType.ACID,
                            sulfurStack,
                            2
                    );
                }
            }
        }

        gardening.registerFertiliser(
                EnumFertiliserType.ALKALINE,
                BotanyItems.POWDER_ASH.get(1),
                1
        );

        gardening.registerFertiliser(
                EnumFertiliserType.ALKALINE,
                BotanyItems.POWDER_PULP.get(1),
                1
        );

        gardening.registerFertiliser(
                EnumFertiliserType.ALKALINE,
                new ItemStack(ItemRegistration.ASH.get()),
                2
        );

        gardening.registerFertiliser(
                EnumFertiliserType.ALKALINE,
                new ItemStack(ItemRegistration.WOOD_PULP.get()),
                2
        );

        gardening.registerFertiliser(
                EnumFertiliserType.NUTRIENT,
                BotanyItems.POWDER_COMPOST.get(1),
                1
        );

        gardening.registerFertiliser(
                EnumFertiliserType.NUTRIENT,
                BotanyItems.POWDER_FERTILISER.get(1),
                1
        );

        gardening.registerFertiliser(
                EnumFertiliserType.NUTRIENT,
                new ItemStack(ItemRegistration.COMPOST.get()),
                2
        );

        gardening.registerFertiliser(
                EnumFertiliserType.NUTRIENT,
                new ItemStack(ItemRegistration.FERTILIZER_COMPOUND.get()),
                2
        );

        addFertiliserRecipes(recipeUtil);
    }

    private ItemStack getStack(
            EnumSoilType type,
            EnumAcidity acidity,
            EnumMoisture moisture,
            boolean weedkiller
    ) {
        IGardeningManager gardening = BotanyCore.getGardening();

        ItemStack stack = new ItemStack(
                gardening.getSoilBlock(type, weedkiller)
        );

        stack.setDamageValue(BlockSoil.getMeta(acidity, moisture));

        return stack;
    }

    private void addFertiliserRecipes(RecipeUtil recipeUtil) {
        IGardeningManager gardening = BotanyCore.getGardening();

        for (EnumMoisture moisture : EnumMoisture.values()) {
            for (EnumAcidity acidity : EnumAcidity.values()) {
                int pH = acidity.ordinal();

                for (EnumSoilType type : EnumSoilType.values()) {
                    Map<EnumFertiliserType, Map<ItemStack, Integer>> fertilisers =
                            gardening.getFertilisers();

                    for (EnumFertiliserType fertiliserType :
                            EnumFertiliserType.values()) {

                        Map<ItemStack, Integer> entries =
                                fertilisers.get(fertiliserType);

                        if (entries == null) {
                            continue;
                        }

                        for (Map.Entry<ItemStack, Integer> entry :
                                entries.entrySet()) {

                            ItemStack fertiliser = entry.getKey();
                            int strengthMax = entry.getValue();

                            for (boolean weedkiller :
                                    new boolean[] {false, true}) {

                                int numOfBlocks = strengthMax * strengthMax;

                                for (int strength = 1;
                                        strength < strengthMax;
                                        ++strength) {

                                    int endPh;

                                    if (fertiliserType == EnumFertiliserType.ACID) {
                                        endPh = pH - strength;
                                    } else if (fertiliserType
                                            == EnumFertiliserType.ALKALINE) {
                                        endPh = pH + strength;
                                    } else {
                                        endPh = type.ordinal() + strength;
                                    }

                                    if (endPh < 0 || endPh > 2 || pH == endPh) {
                                        continue;
                                    }

                                    ItemStack start = getStack(
                                            type,
                                            acidity,
                                            moisture,
                                            weedkiller
                                    );

                                    ItemStack end = getStack(
                                            type,
                                            EnumAcidity.values()[endPh],
                                            moisture,
                                            weedkiller
                                    );

                                    if (!start.isEmpty() && !end.isEmpty()) {
                                        end.setCount(numOfBlocks);

                                        Object[] ingredients =
                                                new Object[numOfBlocks + 1];

                                        for (int i = 0; i < numOfBlocks; ++i) {
                                            ingredients[i] = start.copy();
                                        }

                                        ingredients[numOfBlocks] =
                                                fertiliser.copy();

                                        String recipeName =
                                                fertiliserType.name().toLowerCase(
                                                        Locale.ENGLISH
                                                )
                                                + "_fertiliser_moisture" + moisture
                                                + "_ph" + pH
                                                + "_type" + type
                                                + "_strength" + strength;

                                        recipeUtil.addShapelessRecipe(
                                                recipeName,
                                                end,
                                                ingredients
                                        );
                                    }

                                    numOfBlocks /= 2;
                                }
                            }
                        }
                    }

                    ItemStack start = getStack(
                            type,
                            acidity,
                            moisture,
                            false
                    );

                    ItemStack end = getStack(
                            type,
                            acidity,
                            moisture,
                            true
                    );

                    String recipeName =
                            "weedkiller_moisture" + moisture
                            + "_ph" + pH
                            + "_type" + type;

                    recipeUtil.addShapelessRecipe(
                            recipeName,
                            end,
                            start,
                            start,
                            start,
                            start,
                            "weedkiller"
                    );
                }
            }
        }
    }

    @SubscribeEvent
    public void onFertiliseSoil(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Player player = event.getEntity();

        ItemStack heldItem = player.getItemInHand(
                InteractionHand.MAIN_HAND
        );

        if (heldItem.isEmpty()) {
            return;
        }

        IGardeningManager gardening = BotanyCore.getGardening();

        if (!gardening.isSoil(level.getBlockState(pos).getBlock())) {
            pos = pos.below();
        }

        if (!(level.getBlockState(pos).getBlock()
                instanceof IBlockSoil soilBlock)) {
            return;
        }

        if (gardening.onFertiliseSoil(
                heldItem,
                soilBlock,
                level,
                pos,
                player
        )) {
            return;
        }

        if (gardening.isWeedkiller(heldItem)
                && gardening.addWeedKiller(level, pos)
                && !player.getAbilities().instabuild) {
            heldItem.shrink(1);
        }
    }

    @SubscribeEvent
    public void onBonemeal(BonemealEvent event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();

        if (!(level.getBlockState(pos).getBlock()
                instanceof IBlockSoil soilBlock)) {
            return;
        }

        if (soilBlock.fertilise(level, pos, EnumSoilType.LOAM)) {
            event.setResult(Event.Result.ALLOW);
        }
    }
}
