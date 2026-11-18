package dragonshoard.forestry.factory.recipes.jei.fabricator;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.recipes.jei.ForestryRecipeCategory;
import dragonshoard.forestry.factory.recipes.FabricatorSmeltingRecipeManager;
import dragonshoard.forestry.registration.BlockRegistration;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class FabricatorRecipeCategory extends ForestryRecipeCategory<FabricatorRecipeWrapper> {
    public static final RecipeType<FabricatorRecipeWrapper> RECIPE_TYPE =
            RecipeType.create("forestry", "fabricator", FabricatorRecipeWrapper.class);

    private final IDrawable icon;

    public FabricatorRecipeCategory(IGuiHelper guiHelper) {
        super(guiHelper.createDrawable(
                new ResourceLocation(Constants.MOD_ID, "textures/gui/fabricator.png"),
                20, 16, 136, 54), "block.forestry.fabricator");
        icon = guiHelper.createDrawableItemStack(new ItemStack(BlockRegistration.FABRICATOR.get()));
    }

    @Override
    public RecipeType<FabricatorRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FabricatorRecipeWrapper wrapper, IFocusGroup focuses) {
        var recipe = wrapper.getRecipe();

        if (!recipe.getPlan().isEmpty()) {
            builder.addInputSlot(118, 0).addItemStack(recipe.getPlan());
        }

        FluidStack liquid = recipe.getLiquid();
        List<ItemStack> smeltingInputs = new ArrayList<>();
        if (liquid != null && !liquid.isEmpty()) {
            for (var smelting : FabricatorSmeltingRecipeManager.recipes) {
                FluidStack product = smelting.getProduct();
                if (product != null && product.getFluid() == liquid.getFluid()) {
                    smeltingInputs.add(smelting.getResource());
                }
            }
        }
        if (!smeltingInputs.isEmpty()) {
            builder.addInputSlot(5, 4).addItemStacks(smeltingInputs);
        }

        builder.addOutputSlot(118, 36).addItemStack(recipe.getRecipeOutput());

        var ingredients = recipe.getIngredients();
        int width = recipe.getWidth();
        int height = recipe.getHeight();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = x + y * width;
                if (index < ingredients.size() && !ingredients.get(index).isEmpty()) {
                    builder.addInputSlot(46 + x * 18, y * 18)
                            .addItemStacks(ingredients.get(index));
                }
            }
        }

        if (liquid != null && !liquid.isEmpty()) {
            builder.addInputSlot(6, 32)
                    .setFluidRenderer(2000, false, 16, 16)
                    .addIngredient(ForgeTypes.FLUID_STACK, liquid);
        }
    }

    @Override
    public void draw(FabricatorRecipeWrapper recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        // All machine slots are positioned by the recipe layout.
    }
}
