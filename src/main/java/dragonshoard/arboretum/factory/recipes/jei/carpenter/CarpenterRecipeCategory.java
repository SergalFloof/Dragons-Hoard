package dragonshoard.arboretum.factory.recipes.jei.carpenter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.recipes.jei.ForestryRecipeCategory;
import dragonshoard.arboretum.core.utils.LegacyOreTagUtil;
import dragonshoard.arboretum.registration.BlockRegistration;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Item;

public class CarpenterRecipeCategory extends ForestryRecipeCategory<CarpenterRecipeWrapper> {
    public static final RecipeType<CarpenterRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(Constants.MOD_ID, "carpenter", CarpenterRecipeWrapper.class);

    private final IDrawable tankOverlay;
    private final IDrawableAnimated progressArrow;
    private final IDrawable icon;

    public CarpenterRecipeCategory(IGuiHelper guiHelper) {
        super(guiHelper.createDrawable(
                new ResourceLocation(Constants.ASSETS, "textures/gui/carpenter.png"),
                9, 16, 158, 61), "block.dragonshoard.forestry.carpenter");

        ResourceLocation texture = new ResourceLocation(
                Constants.MOD_ID, "textures/gui/carpenter.png");
        IDrawableStatic arrow = guiHelper.createDrawable(texture, 176, 59, 4, 17);
        progressArrow = guiHelper.createAnimatedDrawable(
                arrow, 200, IDrawableAnimated.StartDirection.BOTTOM, false);
        tankOverlay = guiHelper.createDrawable(texture, 176, 0, 16, 58);
        icon = guiHelper.createDrawableItemStack(new ItemStack(BlockRegistration.CARPENTER.get()));
    }

    @Override
    public RecipeType<CarpenterRecipeWrapper> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CarpenterRecipeWrapper wrapper, IFocusGroup focuses) {
        var recipe = wrapper.getRecipe();
        var grid = recipe.getCraftingGridRecipe();

        if (!recipe.getBox().isEmpty()) {
            builder.addInputSlot(73, 3).addItemStack(recipe.getBox());
        }

        builder.addOutputSlot(70, 34).addItemStack(grid.getOutput());

        var ingredients = grid.getRawIngredients();
        var oreDicts = grid.getOreDicts();
        int width = grid.getWidth();
        int height = grid.getHeight();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = x + y * width;
                if (index >= ingredients.size()) {
                    continue;
                }

                List<ItemStack> acceptedStacks = new ArrayList<>(
                        ingredients.get(index));

                // Legacy Forestry recipes may specify an OreDictionary name
                // instead of concrete stacks. Resolve its modern item tag so
                // JEI can display every item accepted by that ingredient.
                if (index < oreDicts.size()) {
                    String oreName = oreDicts.get(index);
                    if (oreName != null && !oreName.isEmpty()) {
                        ResourceLocation tagId =
                        		LegacyOreTagUtil.getLegacyOreTag(oreName);
                        if (tagId != null) {
                            TagKey<Item> tag =
                                    TagKey.create(Registries.ITEM, tagId);
                            Collections.addAll(
                                    acceptedStacks,
                                    Ingredient.of(tag).getItems());
                        }
                    }
                }

                if (!acceptedStacks.isEmpty()) {
                    builder.addInputSlot(x * 18, 3 + y * 18)
                            .addItemStacks(acceptedStacks);
                }
            }
        }

        var fluid = recipe.getFluidResource();
        if (fluid != null && !fluid.isEmpty()) {
            builder.addInputSlot(141, 1)
                    .setFluidRenderer(10000, false, 16, 58)
                    .addIngredient(ForgeTypes.FLUID_STACK, fluid);
        }
    }

    @Override
    public void draw(CarpenterRecipeWrapper recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        tankOverlay.draw(graphics, 141, 1);
        progressArrow.draw(graphics, 89, 34);
    }
}
