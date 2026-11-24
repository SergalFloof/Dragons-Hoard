
package dragonshoard.binnie.extratrees.modules;


import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.alcohol.GlasswareType;
import dragonshoard.binnie.extratrees.alcohol.ICocktailIngredientProvider;
import dragonshoard.binnie.extratrees.alcohol.drink.DrinkLiquid;
import dragonshoard.binnie.extratrees.items.ExtraTreeItems;
import dragonshoard.binnie.extratrees.items.Food;
import dragonshoard.binnie.extratrees.items.ItemDrink;
import dragonshoard.binnie.extratrees.liquid.Alcohol;
import dragonshoard.binnie.extratrees.liquid.Cocktail;
import dragonshoard.binnie.extratrees.liquid.Juice;
import dragonshoard.binnie.extratrees.liquid.Liqueur;
import dragonshoard.binnie.extratrees.liquid.Spirit;
import dragonshoard.binnie.extratrees.machines.distillery.DistilleryLogic;
import dragonshoard.binnie.extratrees.registration.ExtraTreesBlockRegistration;
import dragonshoard.binnie.extratrees.liquid.MiscFluid;
import dragonshoard.forestry.api.arboriculture.recipes.ExtraTreesRecipeManager;
import dragonshoard.forestry.api.arboriculture.recipes.IBreweryManager;
import dragonshoard.forestry.api.arboriculture.recipes.IDistilleryManager;
import dragonshoard.forestry.api.arboriculture.recipes.IFruitPressManager;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.ISqueezerRecipe;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.fluids.DrinkManager;
import dragonshoard.forestry.core.fluids.FluidType;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.fluids.IFluidDefinition;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import dragonshoard.forestry.core.utils.OreDictUtil;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.registration.ItemRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

@ForestryModule(
        moduleID = ExtraTreesModuleUIDs.ALCOHOL,
        containerID = Constants.EXTRA_TREES_MOD_ID,
        name = "Alcohol",
        unlocalizedDescription = "extratrees.module.alcohol"
)
public class ModuleAlcohol extends BlankForestryModule {

    @Nullable
    public static ItemDrink drink;

    @Nullable
    public static Block blockDrink;


    @Override
    public void registerItemsAndBlocks() {
        drink = ExtraTreesBlockRegistration.registerItem(
                "drink",
                new ItemDrink()
        );

        ExtraTrees.proxy.registerItem(drink);

        // Register all Alcohol module fluids through Forestry.
        Binnie.LIQUID.createLiquids(Juice.values());
        Binnie.LIQUID.createLiquids(Alcohol.values());
        Binnie.LIQUID.createLiquids(Spirit.values());
        Binnie.LIQUID.createLiquids(Liqueur.values());
        Binnie.LIQUID.createLiquids(MiscFluid.values());
    }

    @Override
    public void preInit() {
        registerLiquids(Juice.values());
        registerLiquids(Alcohol.values());
        registerLiquids(Spirit.values());
        registerLiquids(Liqueur.values());

        DrinkManager.registerDrinkLiquid(
                new DrinkLiquid("Water", 13421823, 0.1F, 0.0F, "water")
        );
    }

    @Override
    public void doInit() {
        IBreweryManager breweryManager =
                ExtraTreesRecipeManager.breweryManager;

        IFruitPressManager fruitPressManager =
                ExtraTreesRecipeManager.fruitPressManager;

        if (ForestryAPI.moduleManager.isModuleEnabled("forestry", "apiculture")) {
        	ItemStack wax = new ItemStack(ItemRegistration.BEESWAX.get());
        	ItemStack waxCast = new ItemStack(ItemRegistration.WAX_CAST.get());

            for (GlasswareType glasswareType : GlasswareType.values()) {
                ItemStack result = drink.getStack(glasswareType, null, 8);
                Object[] recipe = glasswareType.getRecipePattern(wax.getItem());

                RecipeManagers.fabricatorManager.addRecipe(
                        waxCast,
                        Fluids.GLASS.getFluid(glasswareType.getRecipeGlassCost()),
                        result,
                        recipe
                );
            }
        }

        if (fruitPressManager != null) {
            for (Juice juice : Juice.values()) {
                String oreName = juice.getSqueezing();

                List<ItemStack> ores = new ArrayList<>(
                        OreDictUtil.getOres(toCropTag(oreName))
                );

                for (Food food : Food.values()) {
                    if (food.getOres().contains(oreName)) {
                        ores.add(food.get(1));
                    }
                }

                for (ItemStack stack : ores) {
                    for (ISqueezerRecipe entry : RecipeManagers.squeezerManager.recipes()) {
                        if (entry.getResources().isEmpty()) {
                            continue;
                        }

                        ItemStack input = entry.getResources().get(0);
                        FluidStack output = entry.getFluidOutput();

                        if (!ItemStack.isSameItemSameTags(stack, input)) {
                            continue;
                        }

                        int amount = output.getAmount();

                        ResourceLocation fluidId =
                                BuiltInRegistries.FLUID.getKey(output.getFluid());

                        if (fluidId != null && "seedoil".equals(fluidId.getPath())) {
                            amount *= 2;
                        }

                        fruitPressManager.addRecipe(stack, juice.get(amount));
                    }
                }
            }
        }

        if (breweryManager != null) {
            for (Alcohol alcohol : Alcohol.values()) {
                FluidType type = alcohol.getType();

                for (String fermentLiquid : alcohol.getFermentationLiquid()) {
                    FluidStack fluid =
                            Binnie.LIQUID.getFluidStack(fermentLiquid);

                    if (fluid != null) {
                        breweryManager.addRecipe(fluid, type.get());
                    }
                }
            }

            breweryManager.addGrainRecipe(
                    OreDictUtil.GRAIN_BARLEY,
                    Alcohol.Ale.get(),
                    OreDictUtil.HOPS
            );

            breweryManager.addGrainRecipe(
                    OreDictUtil.GRAIN_BARLEY,
                    Alcohol.Lager.get(),
                    OreDictUtil.HOPS,
                    ExtraTreeItems.LAGER_YEAST.get(1)
            );

            breweryManager.addGrainRecipe(
                    OreDictUtil.GRAIN_ROASTED,
                    Alcohol.Stout.get(),
                    OreDictUtil.HOPS
            );

            breweryManager.addGrainRecipe(
                    OreDictUtil.GRAIN_CORN,
                    Alcohol.CornBeer.get(),
                    OreDictUtil.HOPS
            );

            breweryManager.addGrainRecipe(
                    OreDictUtil.GRAIN_RYE,
                    Alcohol.RyeBeer.get(),
                    OreDictUtil.HOPS
            );

            breweryManager.addGrainRecipe(
                    OreDictUtil.GRAIN_WHEAT,
                    Alcohol.WheatBeer.get(),
                    OreDictUtil.HOPS
            );

            breweryManager.addGrainRecipe(
                    OreDictUtil.GRAIN_BARLEY,
                    Alcohol.Barley.get()
            );

            breweryManager.addGrainRecipe(
                    OreDictUtil.GRAIN_CORN,
                    Alcohol.Corn.get()
            );

            breweryManager.addGrainRecipe(
                    OreDictUtil.GRAIN_RYE,
                    Alcohol.Rye.get()
            );

            breweryManager.addGrainRecipe(
                    OreDictUtil.GRAIN_WHEAT,
                    Alcohol.Wheat.get()
            );
        }

        addDistillery(
                Alcohol.Apple,
                Spirit.AppleBrandy,
                Spirit.AppleLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Pear,
                Spirit.PearBrandy,
                Spirit.PearLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Apricot,
                Spirit.ApricotBrandy,
                Spirit.ApricotLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Banana,
                Spirit.FruitBrandy,
                Spirit.FruitLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Cherry,
                Spirit.CherryBrandy,
                Spirit.CherryLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Elderberry,
                Spirit.ElderberryBrandy,
                Spirit.ElderberryLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Peach,
                Spirit.FruitBrandy,
                Spirit.FruitLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Plum,
                Spirit.PlumBrandy,
                Spirit.FruitLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Carrot,
                Spirit.FruitBrandy,
                Spirit.Vodka,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.WhiteWine,
                Spirit.Brandy,
                Spirit.Brandy,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.RedWine,
                Spirit.Brandy,
                Spirit.Brandy,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.SparklingWine,
                Spirit.Brandy,
                Spirit.Brandy,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Agave,
                Spirit.Tequila,
                Spirit.Tequila,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Potato,
                Spirit.FruitBrandy,
                Spirit.Vodka,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Citrus,
                Spirit.CitrusBrandy,
                Spirit.FruitLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Cranberry,
                Spirit.FruitBrandy,
                Spirit.FruitLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Pineapple,
                Spirit.FruitBrandy,
                Spirit.FruitLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Tomato,
                Spirit.FruitBrandy,
                Spirit.FruitLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Fruit,
                Spirit.FruitBrandy,
                Spirit.FruitLiquor,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Barley,
                Spirit.Whiskey,
                Spirit.Vodka,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Wheat,
                Spirit.WheatWhiskey,
                Spirit.Vodka,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Rye,
                Spirit.RyeWhiskey,
                Spirit.Vodka,
                Spirit.NeutralSpirit
        );

        addDistillery(
                Alcohol.Corn,
                Spirit.CornWhiskey,
                Spirit.Vodka,
                Spirit.NeutralSpirit
        );
    }

    private void addDistillery(
            final IFluidDefinition source,
            final IFluidDefinition singleDistilled,
            final IFluidDefinition doubleDistilled,
            final IFluidDefinition tripleDistilled
    ) {
        final int inAmount = DistilleryLogic.INPUT_FLUID_AMOUNT;
        final int outAmount1 = inAmount * 4 / 5;
        final int outAmount2 = inAmount * 2 / 5;
        final int outAmount3 = inAmount / 5;

        IDistilleryManager distilleryManager =
                ExtraTreesRecipeManager.distilleryManager;

        distilleryManager.addRecipe(
                source.get(inAmount),
                singleDistilled.get(outAmount1),
                0
        );

        distilleryManager.addRecipe(
                source.get(inAmount),
                doubleDistilled.get(outAmount2),
                1
        );

        distilleryManager.addRecipe(
                source.get(inAmount),
                tripleDistilled.get(outAmount3),
                2
        );

        distilleryManager.addRecipe(
                singleDistilled.get(inAmount),
                doubleDistilled.get(outAmount2),
                0
        );

        distilleryManager.addRecipe(
                singleDistilled.get(inAmount),
                tripleDistilled.get(outAmount3),
                1
        );

        distilleryManager.addRecipe(
                doubleDistilled.get(inAmount),
                tripleDistilled.get(outAmount2),
                0
        );
    }

    private <L extends IFluidDefinition & ICocktailIngredientProvider>
    void registerLiquids(final L[] liquids) {
        Cocktail.registerIngredients(liquids);
    }

    /**
     * Converts the old crop ore-dictionary name into the modern Forge item-tag
     * naming convention used by the fruit lookup.
     */
    private static String toCropTag(final String oreName) {
        if (oreName.startsWith("crop")) {
            String cropName = oreName.substring("crop".length())
                    .toLowerCase(java.util.Locale.ROOT);

            return "forge:crops/" + cropName;
        }

        return oreName;
    }
}
