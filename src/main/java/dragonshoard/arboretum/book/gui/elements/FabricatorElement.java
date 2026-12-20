package dragonshoard.arboretum.book.gui.elements;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraft.world.level.material.Fluid;

import net.minecraftforge.fluids.capability.templates.FluidTank;
import dragonshoard.arboretum.api.recipes.IFabricatorRecipe;
import dragonshoard.arboretum.api.recipes.IFabricatorSmeltingRecipe;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.elements.IngredientElement;
import dragonshoard.arboretum.core.gui.elements.TankElement;
import dragonshoard.arboretum.factory.recipes.FabricatorRecipeManager;
import dragonshoard.arboretum.factory.recipes.FabricatorSmeltingRecipeManager;
import dragonshoard.core.client.gui.Drawable;

@OnlyIn(Dist.CLIENT)
public class FabricatorElement extends SelectionElement<IFabricatorRecipe> {

    private static final ResourceLocation BOOK_CRAFTING_TEXTURE =
            new ResourceLocation(
                    Constants.ASSETS,
                    Constants.TEXTURE_PATH_GUI + "/almanac/crafting.png"
            );

    private static final Drawable FABRICATOR_BACKGROUND =
            new Drawable(BOOK_CRAFTING_TEXTURE, 0, 60, 108, 56);

    private static final Drawable FABRICATOR_TANK_OVERLAY =
            new Drawable(BOOK_CRAFTING_TEXTURE, 109, 61, 16, 16);

    public FabricatorElement(int xPos, int yPos, ItemStack stack) {
        this(xPos, yPos, new ItemStack[]{stack});
    }

    public FabricatorElement(int xPos, int yPos, ItemStack[] stacks) {
        this(
                xPos,
                yPos,
                Stream.of(stacks)
                        .map(FabricatorRecipeManager::getRecipes)
                        .flatMap(Collection::stream)
                        .toArray(IFabricatorRecipe[]::new)
        );
    }

    public FabricatorElement(int xPos, int yPos, IFabricatorRecipe[] recipes) {
        super(xPos, yPos, 108, 58, recipes, 2);

        drawable(0, 2, FABRICATOR_BACKGROUND);
        add(selectedElement);
        setIndex(0);
    }

    @Override
    protected void onIndexUpdate(int index, IFabricatorRecipe recipe) {
        FluidStack liquid = recipe.getLiquid();

        selectedElement.add(new TankElement(
                1,
                33,
                null,
                () -> createTank(liquid),
                FABRICATOR_TANK_OVERLAY,
                16,
                16
        ));

        NonNullList<NonNullList<ItemStack>> ingredients = recipe.getIngredients();

        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                int ingredientIndex = y * 3 + x;

                if (ingredientIndex >= ingredients.size()) {
                    continue;
                }

                NonNullList<ItemStack> items = ingredients.get(ingredientIndex);

                selectedElement.add(new IngredientElement(
                        21 + x * 19,
                        1 + y * 19,
                        Ingredient.of(items.toArray(ItemStack[]::new))
                ));
            }
        }

        ItemStack plan = recipe.getPlan();

        if (!plan.isEmpty()) {
            selectedElement.item(91, 1, plan);
        }

        selectedElement.item(91, 39, recipe.getRecipeOutput());

        NonNullList<ItemStack> smeltingInput = NonNullList.create();
        Fluid recipeFluid = liquid.getFluid();

        for (IFabricatorSmeltingRecipe smelting :
                getSmeltingInputs().getOrDefault(recipeFluid, List.of())) {
            smeltingInput.add(smelting.getResource());
        }

        if (!smeltingInput.isEmpty()) {
            selectedElement.add(new IngredientElement(1, 6, smeltingInput));
        }
    }

    private static IFluidHandler createTank(FluidStack fluidStack) {
        FluidTank tank = new FluidTank(2000);

        if (fluidStack != null && !fluidStack.isEmpty()) {
            tank.fill(fluidStack, IFluidHandler.FluidAction.EXECUTE);
        }

        return tank;
    }

    private static Map<Fluid, List<IFabricatorSmeltingRecipe>> getSmeltingInputs() {
        Map<Fluid, List<IFabricatorSmeltingRecipe>> smeltingInputs = new HashMap<>();

        for (IFabricatorSmeltingRecipe smelting : FabricatorSmeltingRecipeManager.recipes) {
            Fluid fluid = smelting.getProduct().getFluid();

            smeltingInputs
                    .computeIfAbsent(fluid, key -> new ArrayList<>())
                    .add(smelting);
        }

        return smeltingInputs;
    }
}