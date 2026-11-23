
package dragonshoard.binnie.extratrees.integration.jei;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.integration.jei.Drawables;

import dragonshoard.binnie.extratrees.blocks.decor.FenceDescription;
import dragonshoard.binnie.extratrees.blocks.decor.FenceType;

import dragonshoard.binnie.extratrees.integration.jei.brewery.BreweryRecipeCategory;
import dragonshoard.binnie.extratrees.integration.jei.brewery.BreweryRecipeMaker;
import dragonshoard.binnie.extratrees.integration.jei.distillery.DistilleryRecipeCategory;
import dragonshoard.binnie.extratrees.integration.jei.distillery.DistilleryRecipeMaker;
import dragonshoard.binnie.extratrees.integration.jei.fruitpress.FruitPressRecipeCategory;
import dragonshoard.binnie.extratrees.integration.jei.fruitpress.FruitPressRecipeMaker;
import dragonshoard.binnie.extratrees.integration.jei.lumbermill.LumbermillRecipeCategory;
import dragonshoard.binnie.extratrees.integration.jei.lumbermill.LumbermillRecipeMaker;
import dragonshoard.binnie.extratrees.integration.jei.multifence.MultiFenceRecipeRegistryPlugin;

import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;
import dragonshoard.binnie.extratrees.modules.ModuleAlcohol;
import dragonshoard.binnie.extratrees.modules.ModuleWood;
import dragonshoard.binnie.extratrees.wood.WoodManager;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

import java.util.Locale;
import java.util.Optional;

@JeiPlugin
public class ExtraTreesJeiPlugin implements IModPlugin {

    private static final ResourceLocation ID =
            new ResourceLocation(Constants.EXTRA_TREES_MOD_ID, "jei");

    public static mezz.jei.api.helpers.IGuiHelper guiHelper;
    public static Drawables drawables;

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        if (ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.WOOD
        )) {
            registration.registerSubtypeInterpreter(
                    ModuleWood.blockMultiFence.asItem(),
                    (IIngredientSubtypeInterpreter<ItemStack>)
                            (ItemStack itemStack, UidContext context) -> {
                                FenceDescription desc =
                                        WoodManager.getFenceDescription(itemStack);

                                if (desc != null) {
                                    FenceType type =
                                            WoodManager.getFenceType(itemStack);

                                    return type + ":"
                                            + desc.getPlankType()
                                                    .getDesignMaterialName()
                                                    .toLowerCase(Locale.ROOT)
                                            + ":"
                                            + desc.getSecondaryPlankType()
                                                    .getDesignMaterialName()
                                                    .toLowerCase(Locale.ROOT);
                                }

                                return Integer.toString(itemStack.getDamageValue());
                            }
            );
        }

        if (ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.ALCOHOL
        ) && ModuleAlcohol.drink != null) {
            registration.registerSubtypeInterpreter(
                    ModuleAlcohol.drink,
                    (IIngredientSubtypeInterpreter<ItemStack>)
                            (ItemStack itemStack, UidContext context) -> {
                                String glassware =
                                        ModuleAlcohol.drink
                                                .getGlassware(itemStack)
                                                .getName();

                                Optional<FluidStack> fluidStack =
                                        FluidUtil.getFluidContained(itemStack);

                                if (fluidStack.isEmpty()) {
                                    return glassware;
                                }

                                return glassware + ":"
                                        + BuiltInRegistries.FLUID.getKey(
                                                fluidStack.get().getFluid()
                                        );
                            }
            );
        }
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        guiHelper = registration.getJeiHelpers().getGuiHelper();
        drawables = Drawables.getDrawables(guiHelper);

        if (ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.MACHINES
        )) {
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
        if (ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.MACHINES
        )) {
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
    }

    @Override
    public void registerRecipeCatalysts(
            IRecipeCatalystRegistration registration
    ) {
        if (ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.MACHINES
        )) {
            registration.addRecipeCatalyst(
                    ExtraTreeMachine.Lumbermill.get(1),
                    LumbermillRecipeCategory.RECIPE_TYPE
            );

            registration.addRecipeCatalyst(
                    ExtraTreeMachine.Press.get(1),
                    FruitPressRecipeCategory.RECIPE_TYPE
            );

            registration.addRecipeCatalyst(
                    ExtraTreeMachine.BREWERY.get(1),
                    BreweryRecipeCategory.RECIPE_TYPE
            );

            registration.addRecipeCatalyst(
                    ExtraTreeMachine.Distillery.get(1),
                    DistilleryRecipeCategory.RECIPE_TYPE
            );
        }
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        if (ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.WOOD
        )) {
            registration.addRecipeManagerPlugin(
                    new MultiFenceRecipeRegistryPlugin()
            );
        }
    }
}
