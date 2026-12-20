
package dragonshoard.arboretum.core.integration.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

import java.util.Locale;

import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.integration.jei.multifence.MultiFenceRecipeCategory;
import dragonshoard.arboretum.core.integration.jei.multifence.MultiFenceRecipeRegistryPlugin;
import dragonshoard.arboretum.decor.multifence.FenceDescription;
import dragonshoard.arboretum.decor.multifence.MultiFenceManager;
import dragonshoard.arboretum.factory.FactoryMachine;
import dragonshoard.arboretum.factory.integration.jei.brewery.BreweryRecipeCategory;
import dragonshoard.arboretum.factory.integration.jei.brewery.BreweryRecipeMaker;
import dragonshoard.arboretum.factory.integration.jei.distillery.DistilleryRecipeCategory;
import dragonshoard.arboretum.factory.integration.jei.distillery.DistilleryRecipeMaker;
import dragonshoard.arboretum.factory.integration.jei.fruitpress.FruitPressRecipeCategory;
import dragonshoard.arboretum.factory.integration.jei.fruitpress.FruitPressRecipeMaker;
import dragonshoard.arboretum.factory.integration.jei.lumbermill.LumbermillRecipeCategory;
import dragonshoard.arboretum.factory.integration.jei.lumbermill.LumbermillRecipeMaker;
import dragonshoard.arboretum.food.items.ItemDrink;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.ItemRegistration;

@JeiPlugin
public class ForestryJeiPlugin implements IModPlugin {

	private static final ResourceLocation ID =
	        new ResourceLocation(Constants.MOD_ID, "arboretum_jei");

    public static mezz.jei.api.helpers.IGuiHelper guiHelper;
    public static Drawables drawables;

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        if (isArboricultureEnabled()) {
            registration.registerSubtypeInterpreter(
                    BlockRegistration.MULTIFENCE.get().asItem(),
                    (IIngredientSubtypeInterpreter<ItemStack>)
                            (itemStack, context) -> {
                                FenceDescription description =
                                        MultiFenceManager.getDescription(itemStack);

                                if (description == null) {
                                    return Integer.toString(
                                            itemStack.getDamageValue()
                                    );
                                }

                                return description.getFenceType() + ":"
                                        + description.getPrimaryMaterial()
                                                .getDesignMaterialName()
                                                .toLowerCase(Locale.ROOT)
                                        + ":"
                                        + description.getSecondaryMaterial()
                                                .getDesignMaterialName()
                                                .toLowerCase(Locale.ROOT);
                            }
            );
        }

        if (isFoodEnabled()) {
            registration.registerSubtypeInterpreter(
                    ItemRegistration.DRINK.get(),
                    (IIngredientSubtypeInterpreter<ItemStack>)
                            (stack, uidContext) -> {
                                ItemDrink drink = ItemRegistration.DRINK.get();

                                String glassware =
                                        drink.getGlassware(stack).getName();

                                FluidStack fluid =
                                        FluidUtil.getFluidContained(stack)
                                                .orElse(FluidStack.EMPTY);

                                String fluidName = fluid.isEmpty()
                                        ? "empty"
                                        : fluid.getFluid()
                                                .builtInRegistryHolder()
                                                .key()
                                                .location()
                                                .toString();

                                return glassware + ":" + fluidName;
                            }
            );
        
        }
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        guiHelper = registration.getJeiHelpers().getGuiHelper();
        drawables = Drawables.getDrawables(guiHelper);

        if (isArboricultureEnabled()) {
            registration.addRecipeCategories(new MultiFenceRecipeCategory());
        }

        if (isFactoryEnabled()) {
            registration.addRecipeCategories(
                    new LumbermillRecipeCategory(),
                    new FruitPressRecipeCategory(),
                    new BreweryRecipeCategory(),
                    new DistilleryRecipeCategory()
            );
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (!isFactoryEnabled()) {
            return;
        }

        registration.addRecipes(
                LumbermillRecipeCategory.RECIPE_TYPE,
                LumbermillRecipeMaker.create()
        );

        registration.addRecipes(
                FruitPressRecipeCategory.RECIPE_TYPE,
                FruitPressRecipeMaker.create()
        );

        registration.addRecipes(
                BreweryRecipeCategory.RECIPE_TYPE,
                BreweryRecipeMaker.create()
        );

        registration.addRecipes(
                DistilleryRecipeCategory.RECIPE_TYPE,
                DistilleryRecipeMaker.create()
        );
    }

    @Override
    public void registerRecipeCatalysts(
            IRecipeCatalystRegistration registration
    ) {
        if (!isFactoryEnabled()) {
            return;
        }

        registration.addRecipeCatalyst(
                FactoryMachine.LUMBERMILL.get(1),
                LumbermillRecipeCategory.RECIPE_TYPE
        );

        registration.addRecipeCatalyst(
                FactoryMachine.FRUIT_PRESS.get(1),
                FruitPressRecipeCategory.RECIPE_TYPE
        );

        registration.addRecipeCatalyst(
                FactoryMachine.BREWERY.get(1),
                BreweryRecipeCategory.RECIPE_TYPE
        );

        registration.addRecipeCatalyst(
                FactoryMachine.DISTILLERY.get(1),
                DistilleryRecipeCategory.RECIPE_TYPE
        );
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        if (isArboricultureEnabled()) {
            registration.addRecipeManagerPlugin(
                    new MultiFenceRecipeRegistryPlugin()
            );
        }
    }

    private static boolean isFactoryEnabled() {
        return ForestryAPI.moduleManager.isModuleEnabled(
                Constants.ASSETS,
                ForestryModuleUids.FACTORY
        );
    }

    private static boolean isFoodEnabled() {
        return ForestryAPI.moduleManager.isModuleEnabled(
                Constants.ASSETS,
                ForestryModuleUids.FOOD
        );
    }

    private static boolean isArboricultureEnabled() {
        return ForestryAPI.moduleManager.isModuleEnabled(
                Constants.ASSETS,
                ForestryModuleUids.ARBORICULTURE
        );
    }
}
