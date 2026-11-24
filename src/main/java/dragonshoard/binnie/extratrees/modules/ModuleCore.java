
package dragonshoard.binnie.extratrees.modules;

import com.google.common.collect.ImmutableSet;

import dragonshoard.forestry.api.core.Tabs;
import dragonshoard.forestry.api.fuels.EngineBronzeFuel;
import dragonshoard.forestry.api.fuels.FuelManager;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.ICarpenterManager;
import dragonshoard.forestry.api.recipes.IStillManager;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.fluids.ManagerLiquid;
import dragonshoard.forestry.core.items.ItemMisc;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import dragonshoard.forestry.core.utils.RecipeUtil;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.registration.LegacyRecipeRegistry;
import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.blocks.BlockHops;
import dragonshoard.binnie.extratrees.config.ConfigurationMain;
import dragonshoard.binnie.extratrees.items.ExtraTreeItems;
import dragonshoard.binnie.extratrees.items.ExtraTreeLiquid;
import dragonshoard.binnie.extratrees.items.Food;
import dragonshoard.binnie.extratrees.liquid.Juice;
import dragonshoard.binnie.extratrees.items.ItemETFood;
import dragonshoard.binnie.extratrees.items.ItemHammer;
import dragonshoard.binnie.extratrees.items.ItemHops;
import dragonshoard.binnie.extratrees.registration.ExtraTreesBlockRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.fluids.FluidStack;

import java.util.Set;

@ForestryModule(
        moduleID = ExtraTreesModuleUIDs.CORE,
        containerID = Constants.EXTRA_TREES_MOD_ID,
        coreModule = true,
        name = "Core",
        unlocalizedDescription = "extratrees.module.core"
)
public class ModuleCore extends BlankForestryModule {

    public static ItemMisc itemMisc;
    public static Item itemFood;
    public static Item itemHammer;
    public static Item itemDurableHammer;
    public static Item itemHops;

    public static BlockHops hops;

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return ImmutableSet.of(
                new ResourceLocation("forestry", "arboriculture")
        );
    }

    @Override
    public void registerItemsAndBlocks() {
        itemMisc = ExtraTreesBlockRegistration.registerItem(
                "misc",
                new ItemMisc(
                        Tabs.tabArboriculture,
                        ExtraTreeItems.values()
                )
        );
        ExtraTrees.proxy.registerItem(itemMisc);

        Binnie.LIQUID.createLiquids(
                ExtraTreeLiquid.values()
        );

        itemFood = ExtraTreesBlockRegistration.registerItem(
                "food",
                new ItemETFood()
        );
        ExtraTrees.proxy.registerItem(itemFood);

        itemHammer = ExtraTreesBlockRegistration.registerItem(
                "hammer",
                new ItemHammer(false)
        );
        ExtraTrees.proxy.registerItem(itemHammer);

        itemDurableHammer = ExtraTreesBlockRegistration.registerItem(
                "durable_hammer",
                new ItemHammer(true)
        );
        ExtraTrees.proxy.registerItem(itemDurableHammer);

        hops = new BlockHops();

        itemHops = ExtraTreesBlockRegistration.register(
                "hops",
                hops,
                new ItemHops(hops)
        );

        ExtraTrees.proxy.registerBlock(hops);
        ExtraTrees.proxy.registerItem(itemHops);

        Food.registerOreDictionary();

        /*
         * The old OreDictionary.registerOre calls have been removed.
         * Their modern equivalents must be provided through item tag JSON
         * files. The old OreDictionary API no longer exists in this version.
         */
    }

    @Override
    public void preInit() {
        /*
         * The old Hope Field village registration used MapGenStructureIO,
         * which is no longer available in modern Minecraft.
         *
         * Village generation needs a separate structure/feature migration.
         */
        if (ConfigurationMain.hopeField) {
            // Village generation migration deferred.
        }
    }

    @Override
    public void doInit() {
        /*
         * The old VillagerRegistry village creation handler has been removed.
         * Hope Field generation will need to be reimplemented using modern
         * world-generation structures.
         */

    	// Fruit juice and oil recipes.
    	Food.CRABAPPLE.addJuice(Juice.Apple, 10, 150, 10);
    	Food.ORANGE.addJuice(Juice.Orange, 10, 400, 15);
    	Food.KUMQUAT.addJuice(Juice.Kumquat, 10, 300, 10);
    	Food.LIME.addJuice(Juice.Lime, 10, 300, 10);

    	Food.WILD_CHERRY.addOil(20, 50, 5);
    	Food.SOUR_CHERRY.addOil(20, 50, 3);
    	Food.BLACK_CHERRY.addOil(20, 50, 5);

    	Food.Blackthorn.addJuice(Juice.Blackthorn, 10, 50, 5);
    	Food.CHERRY_PLUM.addJuice(Juice.CherryPlum, 10, 100, 60);
    	Food.ALMOND.addOil(20, 80, 5);
    	Food.APRICOT.addJuice(Juice.Apricot, 10, 150, 40);
    	Food.GRAPEFRUIT.addJuice(Juice.Grapefruit, 10, 500, 15);
    	Food.PEACH.addJuice(Juice.Peach, 10, 150, 40);
    	Food.SATSUMA.addJuice(Juice.Orange, 10, 300, 10);
    	Food.BUDDHA_HAND.addJuice(Juice.BuddhaHand, 10, 400, 15);
    	Food.CITRON.addJuice(Juice.Citron, 10, 400, 15);
    	Food.FINGER_LIME.addJuice(Juice.Lime, 10, 300, 10);
    	Food.KEY_LIME.addJuice(Juice.Lime, 10, 300, 10);
    	Food.MANDERIN.addJuice(Juice.Orange, 10, 400, 10);
    	Food.NECTARINE.addJuice(Juice.Peach, 10, 150, 40);
    	Food.POMELO.addJuice(Juice.Pomelo, 10, 300, 10);
    	Food.TANGERINE.addJuice(Juice.Orange, 10, 300, 10);
    	Food.PEAR.addJuice(Juice.Pear, 10, 300, 20);
    	Food.SAND_PEAR.addJuice(Juice.Pear, 10, 200, 10);

    	Food.HAZELNUT.addOil(20, 150, 5);
    	Food.BUTTERNUT.addOil(20, 180, 5);
    	Food.BEECHNUT.addOil(20, 100, 4);
    	Food.PECAN.addOil(29, 50, 2);

    	Food.BANANA.addJuice(Juice.Banana, 10, 100, 30);
    	Food.RED_BANANA.addJuice(Juice.Banana, 10, 100, 30);
    	Food.PLANTAIN.addJuice(Juice.Banana, 10, 100, 40);

    	Food.BRAZIL_NUT.addOil(20, 20, 2);
    	Food.FIG.addOil(20, 50, 3);
    	Food.ACORN.addOil(20, 50, 3);
    	Food.ELDERBERRY.addJuice(Juice.Elderberry, 10, 100, 5);
    	Food.OLIVE.addOil(20, 50, 3);
    	Food.GINGKO_NUT.addOil(20, 50, 5);
    	Food.COFFEE.addOil(15, 20, 2);
    	Food.OSANGE_ORANGE.addJuice(Juice.OsangeOrange, 10, 300, 15);
    	Food.CLOVE.addOil(10, 25, 2);
    	Food.COCONUT.addOil(20, 300, 25);
    	Food.CASHEW.addJuice(Juice.Cashew, 10, 150, 15);
    	Food.AVOCADO.addJuice(Juice.Avocado, 10, 300, 15);
    	Food.NUTMEG.addOil(20, 50, 10);
    	Food.ALLSPICE.addOil(20, 50, 10);
    	Food.CHILLI.addJuice(Juice.Chilli, 10, 100, 10);
    	Food.STAR_ANISE.addOil(10, 100, 10);
    	Food.MANGO.addJuice(Juice.Mango, 10, 400, 20);
    	Food.STARFRUIT.addJuice(Juice.Starfruit, 10, 300, 10);
    	Food.CANDLENUT.addJuice(Juice.Candlenut, 20, 50, 10);
    	Food.CRANBERRY.addJuice(Juice.Cranberry, 10, 50, 5);

        RecipeUtil recipeUtil =
                new RecipeUtil(Constants.EXTRA_TREES_MOD_ID);

        // Hammer recipes.
        recipeUtil.addRecipe(
                "durable_hammer",
                new ItemStack(itemDurableHammer),
                "wiw",
                " s ",
                " s ",
                'w', Blocks.OBSIDIAN,
                'i', Items.GOLD_INGOT,
                's', Items.STICK
        );

        recipeUtil.addRecipe(
                "hammer",
                new ItemStack(itemHammer),
                "wiw",
                " s ",
                " s ",
                'w', "plankWood",
                'i', Items.IRON_INGOT,
                's', Items.STICK
        );

        // Yeast recipes.
        recipeUtil.addRecipe(
                "yeast",
                ExtraTreeItems.YEAST.get(8),
                " m ",
                "mbm",
                'b', Items.BREAD,
                'm', Blocks.BROWN_MUSHROOM
        );

        recipeUtil.addRecipe(
                "lager_yeast",
                ExtraTreeItems.LAGER_YEAST.get(8),
                "mbm",
                " m ",
                'b', Items.BREAD,
                'm', Blocks.BROWN_MUSHROOM
        );

        // Grain recipes.
        recipeUtil.addRecipe(
                "grain_wheat",
                ExtraTreeItems.GRAIN_WHEAT.get(5),
                " s ",
                "sss",
                " s ",
                's', Items.WHEAT_SEEDS
        );

        recipeUtil.addRecipe(
                "grain_barley",
                ExtraTreeItems.GRAIN_BARLEY.get(3),
                " s ",
                "s  ",
                " s ",
                's', ExtraTreeItems.GRAIN_WHEAT.get(1)
        );

        recipeUtil.addRecipe(
                "grain_corn",
                ExtraTreeItems.GRAIN_CORN.get(3),
                " s ",
                "  s",
                " s ",
                's', ExtraTreeItems.GRAIN_WHEAT.get(1)
        );

        recipeUtil.addRecipe(
                "grain_rye",
                ExtraTreeItems.GRAIN_RYE.get(3),
                "   ",
                "s s",
                " s ",
                's', ExtraTreeItems.GRAIN_WHEAT.get(1)
        );

        // Other crafting recipes.
        recipeUtil.addRecipe(
                "proven_gear",
                ExtraTreeItems.PROVEN_GEAR.get(1),
                " s ",
                "s s",
                " s ",
                's', new ItemStack(ItemRegistration.IMPREGNATED_STICK.get())
        );

        recipeUtil.addRecipe(
                "glass_fitting",
                ExtraTreeItems.GLASS_FITTING.get(6),
                "s s",
                " i ",
                "s s",
                'i', Items.IRON_INGOT,
                's', Items.STICK
        );

        // Grain roasting recipes.
        LegacyRecipeRegistry.addSmelting(
                ExtraTreeItems.GRAIN_WHEAT.get(1),
                ExtraTreeItems.GRAIN_ROASTED.get(1),
                0.0F
        );

        LegacyRecipeRegistry.addSmelting(
                ExtraTreeItems.GRAIN_RYE.get(1),
                ExtraTreeItems.GRAIN_ROASTED.get(1),
                0.0F
        );

        LegacyRecipeRegistry.addSmelting(
                ExtraTreeItems.GRAIN_CORN.get(1),
                ExtraTreeItems.GRAIN_ROASTED.get(1),
                0.0F
        );

        LegacyRecipeRegistry.addSmelting(
                ExtraTreeItems.GRAIN_BARLEY.get(1),
                ExtraTreeItems.GRAIN_ROASTED.get(1),
                0.0F
        );

        /*
         * The old optional Equivalent Exchange 3 reflection recipe has been
         * omitted. Its old ItemIds API is not compatible with this version.
         */

        ICarpenterManager carpenterManager =
                RecipeManagers.carpenterManager;

        IStillManager stillManager =
                RecipeManagers.stillManager;

        stillManager.addRecipe(
                25,
                ExtraTreeLiquid.Resin.get(5),
                ExtraTreeLiquid.Turpentine.get(3)
        );

        ItemStack beeswax =
                new ItemStack(ItemRegistration.BEESWAX.get());

        carpenterManager.addRecipe(
                25,
                ExtraTreeLiquid.Turpentine.get(50),
                ItemStack.EMPTY,
                itemMisc.getStack(ExtraTreeItems.WOOD_WAX, 4),
                "x",
                'x', beeswax
        );

        FluidStack creosoteOil =
                Binnie.LIQUID.getFluidStack(
                        ManagerLiquid.CREOSOTE,
                        50
                );

        if (creosoteOil != null) {
            carpenterManager.addRecipe(
                    25,
                    creosoteOil,
                    ItemStack.EMPTY,
                    itemMisc.getStack(ExtraTreeItems.WOOD_WAX, 1),
                    "x",
                    'x', beeswax
            );
        }

        // Bronze engine fuels.
        FuelManager.bronzeEngineFuel.put(
                ExtraTreeLiquid.Sap.get(1).getFluid(),
                new EngineBronzeFuel(
                        ExtraTreeLiquid.Sap.get(1).getFluid(),
                        20,
                        10000,
                        1
                )
        );

        FuelManager.bronzeEngineFuel.put(
                ExtraTreeLiquid.Resin.get(1).getFluid(),
                new EngineBronzeFuel(
                        ExtraTreeLiquid.Resin.get(1).getFluid(),
                        30,
                        10000,
                        1
                )
        );
    }
}
