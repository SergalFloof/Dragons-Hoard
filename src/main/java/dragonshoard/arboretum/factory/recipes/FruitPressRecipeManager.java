
package dragonshoard.arboretum.factory.recipes;


import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import dragonshoard.arboretum.api.arboriculture.recipes.IFruitPressManager;
import dragonshoard.arboretum.api.arboriculture.recipes.IFruitPressRecipe;
import dragonshoard.arboretum.core.items.ItemFruit;
import dragonshoard.arboretum.factory.machines.fruitpress.recipes.FruitPressRecipe;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import java.util.Collection;

public class FruitPressRecipeManager implements IFruitPressManager {

    // Map<input fruit item, recipes containing input fruit and output fluid>
    private static final Multimap<Item, IFruitPressRecipe> recipes =
            ArrayListMultimap.create();

    public static boolean isInput(final ItemStack itemStack) {
        return getOutput(itemStack) != null;
    }

    @Nullable
    public static FluidStack getOutput(final ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return null;
        }

        final Item item = itemStack.getItem();

        for (final IFruitPressRecipe recipe : recipes.get(item)) {
            if (matchesInput(itemStack, recipe.getInput())) {
                return recipe.getOutput();
            }
        }

        return null;
    }

    /**
     * Forestry fruits share one Item and store their individual variant in NBT.
     * Compare the variant rather than treating every fruit stack as identical.
     */
    private static boolean matchesInput(
            final ItemStack candidate,
            final ItemStack recipeInput
    ) {
        if (candidate.isEmpty() || recipeInput.isEmpty()
                || candidate.getItem() != recipeInput.getItem()) {
            return false;
        }

        if (candidate.getItem() instanceof ItemFruit) {
            return ItemFruit.getFruit(candidate) == ItemFruit.getFruit(recipeInput);
        }

        return true;
    }

    /** Returns the active fruit press recipe inputs for slot diagnostics. */
    public static String describeRecipes() {
        StringBuilder description = new StringBuilder();
        description.append("count=").append(recipes.size());

        for (IFruitPressRecipe recipe : recipes.values()) {
            ItemStack input = recipe.getInput();
            description.append("; input=")
                    .append(input.getItem())
                    .append(", fruit=")
                    .append(input.getItem() instanceof ItemFruit
                            ? ItemFruit.getFruit(input).getSerializedName()
                            : "not-a-forestry-fruit")
                    .append(", tag=")
                    .append(input.getTag());
        }

        return description.toString();
    }
    public void addRecipe(
            final ItemStack stack,
            final FluidStack fluid
    ) {
        if (getOutput(stack) != null) {
            return;
        }

        final Item item = stack.getItem();

        recipes.put(
                item,
                new FruitPressRecipe(stack, fluid)
        );
    }

    @Override
    public boolean addRecipe(final IFruitPressRecipe recipe) {
        final Item item = recipe.getInput().getItem();
        return recipes.put(item, recipe);
    }

    @Override
    public boolean removeRecipe(final IFruitPressRecipe recipe) {
        final Item item = recipe.getInput().getItem();
        return recipes.get(item).remove(recipe);
    }

    @Override
    public Collection<IFruitPressRecipe> recipes() {
        return recipes.values();
    }
}
