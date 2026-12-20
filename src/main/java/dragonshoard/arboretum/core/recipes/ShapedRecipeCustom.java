
package dragonshoard.arboretum.core.recipes;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import dragonshoard.arboretum.api.recipes.IDescriptiveRecipe;
import dragonshoard.arboretum.core.utils.ItemStackUtil;
import dragonshoard.arboretum.worktable.inventory.InventoryCraftingForestry;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

public class ShapedRecipeCustom implements IDescriptiveRecipe {

    private final NonNullList<NonNullList<ItemStack>> input;
    private final NonNullList<String> oreDicts;
    private final ItemStack output;

    private final int width;
    private final int height;
    private final boolean mirrored;

    public ShapedRecipeCustom(ItemStack result, Object... recipe) {
        if (result == null || result.isEmpty()) {
            throw new IllegalArgumentException(
                    "Shaped recipe output cannot be empty.");
        }

        output = result.copy();

        if (recipe == null || recipe.length == 0) {
            throw new IllegalArgumentException(
                    "Shaped recipe has no pattern.");
        }

        int index = 0;
        boolean allowMirroring = true;

        if (recipe[index] instanceof Boolean) {
            allowMirroring = (Boolean) recipe[index++];

            if (index < recipe.length
                    && recipe[index] instanceof Object[]) {
                recipe = (Object[]) recipe[index];
                index = 0;
            }
        }

        mirrored = allowMirroring;

        StringBuilder shape = new StringBuilder();
        int recipeWidth = 0;
        int recipeHeight = 0;

        if (index < recipe.length
                && recipe[index] instanceof String[]) {
            String[] rows = (String[]) recipe[index++];

            if (rows.length == 0 || rows[0].isEmpty()) {
                throw invalidRecipe(recipe);
            }

            recipeWidth = rows[0].length();
            recipeHeight = rows.length;

            for (String row : rows) {
                if (row == null || row.length() != recipeWidth) {
                    throw invalidRecipe(recipe);
                }

                shape.append(row);
            }
        } else {
            while (index < recipe.length
                    && recipe[index] instanceof String) {
                String row = (String) recipe[index++];

                if (recipeHeight == 0) {
                    recipeWidth = row.length();
                } else if (row.length() != recipeWidth) {
                    throw invalidRecipe(recipe);
                }

                shape.append(row);
                recipeHeight++;
            }
        }

        if (recipeWidth <= 0
                || recipeHeight <= 0
                || shape.length() != recipeWidth * recipeHeight
                || (recipe.length - index) % 2 != 0) {
            throw invalidRecipe(recipe);
        }

        width = recipeWidth;
        height = recipeHeight;

        Map<Character, NonNullList<ItemStack>> itemMap =
                new HashMap<>();
        Map<Character, String> oreMap = new HashMap<>();

        for (; index < recipe.length; index += 2) {
            if (!(recipe[index] instanceof Character character)) {
                throw invalidRecipe(recipe);
            }

            Object ingredient = recipe[index + 1];
            NonNullList<ItemStack> stacks = NonNullList.create();

            if (ingredient instanceof ItemStack stack) {
                if (!stack.isEmpty()) {
                    stacks.add(stack.copy());
                }
            } else if (ingredient instanceof ItemStack[] ingredientStacks) {
                for (ItemStack stack : ingredientStacks) {
                    if (stack != null && !stack.isEmpty()) {
                        stacks.add(stack.copy());
                    }
                }
            } else if (ingredient instanceof Item item) {
                stacks.add(new ItemStack(item));
            } else if (ingredient instanceof Block block) {
                Item blockItem = block.asItem();

                if (blockItem != Items.AIR) {
                    stacks.add(new ItemStack(blockItem));
                }
            } else if (ingredient instanceof String oreName) {
                oreMap.put(character, oreName);
            } else {
                throw invalidRecipe(recipe);
            }

            itemMap.put(character, stacks);
        }

        input = NonNullList.withSize(
                shape.length(),
                NonNullList.create());

        oreDicts = NonNullList.withSize(shape.length(), "");

        for (int i = 0; i < shape.length(); i++) {
            char character = shape.charAt(i);

            NonNullList<ItemStack> stacks = itemMap.get(character);
            if (stacks != null) {
                input.set(i, stacks);
            }

            String oreName = oreMap.get(character);
            if (oreName != null) {
                oreDicts.set(i, oreName);
            }
        }
    }

    private IllegalArgumentException invalidRecipe(Object[] recipe) {
        return new IllegalArgumentException(
                "Invalid shaped recipe: "
                        + Arrays.toString(recipe)
                        + " -> "
                        + output);
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public NonNullList<NonNullList<ItemStack>> getRawIngredients() {
        return input;
    }

    @Override
    public NonNullList<String> getOreDicts() {
        return oreDicts;
    }

    @Override
    public ItemStack getOutput() {
        return output.copy();
    }

    public boolean matches(InventoryCraftingForestry inventory) {
        for (int startX = 0;
                startX <= inventory.getWidth() - width;
                startX++) {
            for (int startY = 0;
                    startY <= inventory.getHeight() - height;
                    startY++) {

                if (checkMatch(inventory, startX, startY, false)) {
                    return true;
                }

                if (mirrored
                        && checkMatch(inventory, startX, startY, true)) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean checkMatch(
            InventoryCraftingForestry inventory,
            int startX,
            int startY,
            boolean mirror) {

        for (int x = 0; x < inventory.getWidth(); x++) {
            for (int y = 0; y < inventory.getHeight(); y++) {
                int subX = x - startX;
                int subY = y - startY;

                int ingredientIndex = -1;

                if (subX >= 0
                        && subY >= 0
                        && subX < width
                        && subY < height) {

                    int patternX = mirror
                            ? width - subX - 1
                            : subX;

                    ingredientIndex = patternX + subY * width;
                }

                ItemStack stack = inventory.getItem(
                        x + y * inventory.getWidth());

                if (ingredientIndex < 0) {
                    if (!stack.isEmpty()) {
                        return false;
                    }
                    continue;
                }

                NonNullList<ItemStack> accepted =
                        input.get(ingredientIndex);
                String oreName = oreDicts.get(ingredientIndex);

                // A pattern character with no mapped ingredient represents
                // an empty cell, just like a space in the original recipe.
                if (accepted.isEmpty() && oreName.isEmpty()) {
                    if (!stack.isEmpty()) {
                        return false;
                    }
                    continue;
                }

                if (!matchesIngredient(stack, accepted, oreName)) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean matchesIngredient(
            ItemStack stack,
            NonNullList<ItemStack> accepted,
            String oreName) {

        if (stack.isEmpty()) {
            return false;
        }

        for (ItemStack ingredient : accepted) {
            if (ItemStackUtil.isCraftingEquivalent(ingredient, stack)) {
                return true;
            }
        }

        return !oreName.isEmpty()
                && ItemStackUtil.isCraftingEquivalent(
                        ItemStack.EMPTY,
                        stack,
                        oreName,
                        false);
    }

    public static ShapedRecipeCustom createShapedRecipe(
            ItemStack product,
            Object... materials) {
        return new ShapedRecipeCustom(product, materials);
    }
}
