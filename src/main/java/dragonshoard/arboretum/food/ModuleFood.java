
package dragonshoard.arboretum.food;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.arboriculture.recipes.IBreweryManager;
import dragonshoard.arboretum.api.arboriculture.recipes.IDistilleryManager;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.fluids.DrinkManager;
import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.core.fluids.IFluidDefinition;
import dragonshoard.arboretum.core.utils.OreDictUtil;
import dragonshoard.arboretum.factory.items.FactoryItems;
import dragonshoard.arboretum.factory.machines.distillery.DistilleryLogic;
import dragonshoard.arboretum.food.drinks.DrinkLiquid;
import dragonshoard.arboretum.food.drinks.GlasswareType;
import dragonshoard.arboretum.food.drinks.ICocktailIngredientProvider;
import dragonshoard.arboretum.food.fluids.Alcohol;
import dragonshoard.arboretum.food.fluids.Cocktail;
import dragonshoard.arboretum.food.fluids.Juice;
import dragonshoard.arboretum.food.fluids.Liqueur;
import dragonshoard.arboretum.food.fluids.Spirit;
import dragonshoard.arboretum.food.items.ItemRegistryFood;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.registration.ItemRegistration;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

@ForestryModule(
        containerID = Constants.ASSETS,
        moduleID = ForestryModuleUids.FOOD,
        name = "Food",
        url = Constants.URL,
        unlocalizedDescription = "for.module.food.description"
)
public class ModuleFood extends BlankForestryModule {

    @Nullable
    private static ItemRegistryFood items;

    public static ItemRegistryFood getItems() {
        return Preconditions.checkNotNull(items);
    }

    @Override
    public void registerItemsAndBlocks() {
        // Food items are registered through ItemRegistration.
        // Resolve them after Forge has processed the item registry event.
    }

    public static void initializeRegistries() {
        items = new ItemRegistryFood();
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

    private static <L extends IFluidDefinition & ICocktailIngredientProvider>
    void registerLiquids(L[] liquids) {
        Cocktail.registerIngredients(liquids);
    }
    

@Override
public void doInit() {
    // Glassware crafting recipes
    if (ForestryAPI.moduleManager.isModuleEnabled(
    		Constants.ASSETS, "apiculture")) {

        ItemStack wax = new ItemStack(ItemRegistration.BEESWAX.get());
        ItemStack waxCast = new ItemStack(ItemRegistration.WAX_CAST.get());

        for (GlasswareType glasswareType : GlasswareType.values()) {
            ItemStack result = ItemRegistration.DRINK.get()
                    .getStack(glasswareType, null, 8);

            Object[] recipe =
                    glasswareType.getRecipePattern(wax.getItem());

            RecipeManagers.fabricatorManager.addRecipe(
                    waxCast,
                    Fluids.GLASS.getFluid(
                            glasswareType.getRecipeGlassCost()
                    ),
                    result,
                    recipe
            );
        }
    }

    // Brewery recipes
    IBreweryManager breweryManager = RecipeManagers.breweryManager;

    if (breweryManager != null) {
        for (Alcohol alcohol : Alcohol.values()) {
            for (IFluidDefinition fermentLiquid
                    : alcohol.getFermentationLiquid()) {

                FluidStack fluid = fermentLiquid.get();

                if (!fluid.isEmpty()) {
                    breweryManager.addRecipe(
                            fluid,
                            alcohol.getType().get()
                    );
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
                FactoryItems.LAGER_YEAST.get(1)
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

    // Distillery recipes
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

private static void addDistillery(
        IFluidDefinition source,
        IFluidDefinition singleDistilled,
        IFluidDefinition doubleDistilled,
        IFluidDefinition tripleDistilled) {

    int inputAmount = DistilleryLogic.INPUT_FLUID_AMOUNT;
    int outputAmount1 = inputAmount * 4 / 5;
    int outputAmount2 = inputAmount * 2 / 5;
    int outputAmount3 = inputAmount / 5;

    IDistilleryManager manager = RecipeManagers.distilleryManager;

    manager.addRecipe(
            source.get(inputAmount),
            singleDistilled.get(outputAmount1),
            0
    );

    manager.addRecipe(
            source.get(inputAmount),
            doubleDistilled.get(outputAmount2),
            1
    );

    manager.addRecipe(
            source.get(inputAmount),
            tripleDistilled.get(outputAmount3),
            2
    );

    manager.addRecipe(
            singleDistilled.get(inputAmount),
            doubleDistilled.get(outputAmount2),
            0
    );

    manager.addRecipe(
            singleDistilled.get(inputAmount),
            tripleDistilled.get(outputAmount3),
            1
    );

    manager.addRecipe(
            doubleDistilled.get(inputAmount),
            tripleDistilled.get(outputAmount2),
            0
    );
}

}
