package dragonshoard.arboretum.book.gui.elements;

import java.util.Collection;
import java.util.stream.Stream;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import dragonshoard.arboretum.api.recipes.ICarpenterRecipe;
import dragonshoard.arboretum.api.recipes.IDescriptiveRecipe;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.elements.IngredientElement;
import dragonshoard.arboretum.core.gui.elements.TankElement;
import dragonshoard.arboretum.factory.recipes.CarpenterRecipeManager;
import dragonshoard.core.client.gui.Drawable;

@OnlyIn(Dist.CLIENT)
public class CarpenterElement extends SelectionElement<ICarpenterRecipe> {

    private static final ResourceLocation BOOK_CRAFTING_TEXTURE =
            new ResourceLocation(
                    Constants.ASSETS,
                    Constants.TEXTURE_PATH_GUI + "/almanac/crafting.png");

    private static final Drawable CARPENTER_BACKGROUND =
            new Drawable(BOOK_CRAFTING_TEXTURE, 0, 0, 108, 60);

    private static final Drawable CARPENTER_TANK_OVERLAY =
            new Drawable(BOOK_CRAFTING_TEXTURE, 109, 1, 16, 58);

    public CarpenterElement(int xPos, int yPos, ItemStack stack) {
        this(xPos, yPos, new ItemStack[]{stack});
    }

    public CarpenterElement(int xPos, int yPos, ItemStack[] stacks) {
        this(
                xPos,
                yPos,
                Stream.of(stacks)
                        .map(CarpenterRecipeManager::getRecipes)
                        .flatMap(Collection::stream)
                        .toArray(ICarpenterRecipe[]::new));
    }

    public CarpenterElement(
            int xPos,
            int yPos,
            ICarpenterRecipe[] recipes) {

        super(xPos, yPos, 108, 62, recipes, 2);

        drawable(0, 2, CARPENTER_BACKGROUND);
        add(selectedElement);
        setIndex(0);
    }

    @Override
    protected void onIndexUpdate(int index, ICarpenterRecipe recipe) {

        selectedElement.add(new TankElement(
                91,
                1,
                null,
                () -> createTank(recipe.getFluidResource()),
                CARPENTER_TANK_OVERLAY));

        IDescriptiveRecipe gridRecipe =
                recipe.getCraftingGridRecipe();

        NonNullList<NonNullList<ItemStack>> ingredients =
                gridRecipe.getRawIngredients();

        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {

                int ingredientIndex = y * 3 + x;

                if (ingredientIndex >= ingredients.size()) {
                    continue;
                }

                NonNullList<ItemStack> items =
                        ingredients.get(ingredientIndex);

                selectedElement.add(new IngredientElement(
                        1 + x * 19,
                        3 + y * 19,
                        items));
            }
        }

        selectedElement.item(71, 41, gridRecipe.getOutput());
    }

    private static IFluidHandler createTank(FluidStack fluid) {
        FluidTank tank = new FluidTank(Constants.PROCESSOR_TANK_CAPACITY);

        if (fluid != null && !fluid.isEmpty()) {
            tank.fill(fluid.copy(), IFluidHandler.FluidAction.EXECUTE);
        }

        return tank;
    }
}