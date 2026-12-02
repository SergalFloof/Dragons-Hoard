
package dragonshoard.forestry.food;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.food.items.ItemRegistryFood;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.core.fluids.DrinkManager;
import dragonshoard.forestry.core.fluids.IFluidDefinition;
import dragonshoard.forestry.food.drinks.DrinkLiquid;
import dragonshoard.forestry.food.drinks.ICocktailIngredientProvider;
import dragonshoard.forestry.food.fluids.Alcohol;
import dragonshoard.forestry.food.fluids.Cocktail;
import dragonshoard.forestry.food.fluids.Juice;
import dragonshoard.forestry.food.fluids.Liqueur;
import dragonshoard.forestry.food.fluids.Spirit;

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
}
