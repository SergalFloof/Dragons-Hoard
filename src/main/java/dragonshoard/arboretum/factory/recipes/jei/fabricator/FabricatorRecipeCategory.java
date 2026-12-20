package dragonshoard.arboretum.factory.recipes.jei.fabricator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.recipes.jei.ForestryRecipeCategory;
import dragonshoard.arboretum.core.utils.LegacyOreTagUtil;
import dragonshoard.arboretum.factory.recipes.FabricatorSmeltingRecipeManager;
import dragonshoard.arboretum.registration.BlockRegistration;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fluids.FluidStack;

public class FabricatorRecipeCategory extends ForestryRecipeCategory<FabricatorRecipeWrapper> {
    public static final RecipeType<FabricatorRecipeWrapper> RECIPE_TYPE =
            RecipeType.create(Constants.MOD_ID, "fabricator", FabricatorRecipeWrapper.class);

    private final IDrawable icon;

    public FabricatorRecipeCategory(IGuiHelper guiHelper) {
        super(guiHelper.createDrawable(
                new ResourceLocation(Constants.ASSETS, "textures/gui/fabricator.png"),
                20, 16, 136, 54), "block.dragonshoard.forestry.fabricator");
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
        var smeltingRecipe = wrapper.getSmeltingRecipe();
        if (smeltingRecipe != null) {
            builder.addInputSlot(28, 18)
                    .addItemStack(smeltingRecipe.getResource());

            FluidStack moltenProduct = smeltingRecipe.getProduct();
            if (moltenProduct != null && !moltenProduct.isEmpty()) {
                builder.addOutputSlot(92, 18)
                        .setFluidRenderer(10000, false, 16, 16)
                        .addIngredient(ForgeTypes.FLUID_STACK, moltenProduct);
            }
            return;
        }

        var recipe = wrapper.getFabricatorRecipe();
        if (recipe == null) {
            return;
        }

        if (!recipe.getPlan().isEmpty()) {
            builder.addInputSlot(118, 0).addItemStack(recipe.getPlan());
        }

        FluidStack liquid = recipe.getLiquid();
        List<ItemStack> smeltingInputs = new ArrayList<>();
        if (liquid != null && !liquid.isEmpty()) {
            for (var smelting : FabricatorSmeltingRecipeManager.recipes) {
                FluidStack product = smelting.getProduct();
                if (product != null && product.getFluid() == liquid.getFluid()) {
                    ItemStack resource = smelting.getResource();
                    if (resource != null && !resource.isEmpty()) {
                        smeltingInputs.add(resource);
                    }
                }
            }
        }
        if (!smeltingInputs.isEmpty()) {
            builder.addInputSlot(5, 4).addItemStacks(smeltingInputs);
        }

        builder.addOutputSlot(118, 36).addItemStack(recipe.getRecipeOutput());

        var ingredients = recipe.getIngredients();
        var oreDicts = recipe.getOreDicts();
        int width = recipe.getWidth();
        int height = recipe.getHeight();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = x + y * width;
                if (index >= ingredients.size()) {
                    continue;
                }

                List<ItemStack> acceptedStacks = new ArrayList<>(ingredients.get(index));

                // Resolve legacy OreDictionary ingredients to modern item tags,
                // otherwise JEI receives an empty slot for these recipe inputs.
                if (index < oreDicts.size()) {
                    String oreName = oreDicts.get(index);
                    if (oreName != null && !oreName.isEmpty()) {
                        ResourceLocation tagId = LegacyOreTagUtil.getLegacyOreTag(oreName);
                        if (tagId != null) {
                            TagKey<Item> tag = TagKey.create(Registries.ITEM, tagId);
                            Collections.addAll(acceptedStacks, Ingredient.of(tag).getItems());
                        }
                    }
                }

                if (!acceptedStacks.isEmpty()) {
                    builder.addInputSlot(46 + x * 18, y * 18)
                            .addItemStacks(acceptedStacks);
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
