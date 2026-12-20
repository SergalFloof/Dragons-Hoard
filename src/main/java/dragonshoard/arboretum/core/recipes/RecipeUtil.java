package dragonshoard.arboretum.core.recipes;

import javax.annotation.Nullable;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import dragonshoard.arboretum.api.recipes.IDescriptiveRecipe;
import dragonshoard.arboretum.core.utils.ItemStackUtil;
import dragonshoard.arboretum.registration.LegacyRecipeRegistry;
import dragonshoard.arboretum.worktable.inventory.InventoryCraftingForestry;
import dragonshoard.core.util.CoreItemStackUtil;

public abstract class RecipeUtil {

    private RecipeUtil() {
    }

    /**
     * Finds a crafting grid that can make the same result as the requested
     * recipe using ingredients available in the worktable inventory.
     */
    @Nullable
    public static InventoryCraftingForestry getCraftRecipe(
            InventoryCraftingForestry originalCrafting,
            NonNullList<ItemStack> availableItems,
            Level level,
            Recipe<?> recipe) {

        if (!matchesRecipe(recipe, originalCrafting, level)) {
            return null;
        }

        ItemStack expectedOutput =
                assembleRecipe(recipe, originalCrafting, level);

        if (expectedOutput.isEmpty()) {
            return null;
        }

        InventoryCraftingForestry crafting =
                new InventoryCraftingForestry();

        NonNullList<ItemStack> stockCopy =
        		CoreItemStackUtil.condenseStacks(availableItems);

        for (int slot = 0;
                slot < originalCrafting.getContainerSize();
                slot++) {

            ItemStack stackInSlot = originalCrafting.getItem(slot);

            if (stackInSlot.isEmpty()) {
                continue;
            }

            ItemStack equivalent = getCraftingEquivalent(
                    stockCopy,
                    originalCrafting,
                    slot,
                    level,
                    recipe,
                    expectedOutput);

            if (equivalent.isEmpty()) {
                return null;
            }

            crafting.setItem(slot, equivalent);
        }

        if (matchesRecipe(recipe, crafting, level)) {
            ItemStack output = assembleRecipe(recipe, crafting, level);

            if (ItemStack.isSameItemSameTags(output, expectedOutput)
                    && output.getCount() == expectedOutput.getCount()) {
                return crafting;
            }
        }

        return null;
    }

    private static ItemStack getCraftingEquivalent(
            NonNullList<ItemStack> stockCopy,
            InventoryCraftingForestry crafting,
            int slot,
            Level level,
            Recipe<?> recipe,
            ItemStack expectedOutput) {

        ItemStack originalStack = crafting.getItem(slot);

        for (ItemStack stockStack : stockCopy) {
            if (stockStack.isEmpty()) {
                continue;
            }

            ItemStack singleStockStack = stockStack.copy();
            singleStockStack.setCount(1);
            crafting.setItem(slot, singleStockStack);

            if (matchesRecipe(recipe, crafting, level)) {
                ItemStack output = assembleRecipe(recipe, crafting, level);

                if (ItemStack.isSameItemSameTags(output, expectedOutput)
                        && output.getCount() == expectedOutput.getCount()) {
                    crafting.setItem(slot, originalStack);
                    return stockStack.split(1);
                }
            }
        }

        crafting.setItem(slot, originalStack);
        return ItemStack.EMPTY;
    }

    /**
     * Invokes Recipe.matches while avoiding wildcard-capture errors.
     *
     * The recipe is still responsible for validating the container type it
     * supports. The cast is confined to this compatibility helper.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static boolean matchesRecipe(
            Recipe<?> recipe,
            Container container,
            Level level) {

        return ((Recipe) recipe).matches(container, level);
    }

    /**
     * Assembles a recipe result while avoiding wildcard-capture errors.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static ItemStack assembleRecipe(
            Recipe<?> recipe,
            Container container,
            Level level) {

        return ((Recipe) recipe).assemble(container, level.registryAccess());
    }

    /**
     * Returns all registered recipes matching the supplied crafting grid.
     */
    public static List<Recipe<?>> findMatchingRecipes(
            Container inventory,
            Level level) {

        return level.getRecipeManager()
                .getRecipes()
                .stream()
                .filter(recipe -> matchesRecipe(recipe, inventory, level))
                .collect(Collectors.toList());
    }
    
    /**
     * Copies the crafting inventory into a two-dimensional grid.
     * The first index is the X coordinate, the second is the Y coordinate.
     */
    public static ItemStack[][] getResources(InventoryCraftingForestry inventory) {
        int width = inventory.getWidth();
        int height = inventory.getHeight();

        ItemStack[][] resources = new ItemStack[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                resources[x][y] = inventory.getItem(x + y * width).copy();
            }
        }

        return resources;
    }

    /**
     * Checks a shaped fabricator recipe against the supplied crafting grid.
     * Returns the ore-dictionary replacement tags used by the matching
     * ingredients, or null if the recipe does not match.
     */
    @Nullable
    public static String[][] matches(
            NonNullList<NonNullList<ItemStack>> ingredients,
            NonNullList<String> oreDicts,
            int recipeWidth,
            int recipeHeight,
            ItemStack[][] resources) {

        int gridWidth = resources.length;
        int gridHeight = gridWidth == 0 ? 0 : resources[0].length;

        if (recipeWidth > gridWidth || recipeHeight > gridHeight) {
            return null;
        }

        for (int startX = 0; startX <= gridWidth - recipeWidth; startX++) {
            for (int startY = 0; startY <= gridHeight - recipeHeight; startY++) {
                for (boolean mirror : new boolean[] {false, true}) {
                    String[][] matchedTags =
                            new String[gridWidth][gridHeight];

                    boolean matched = true;

                    for (int x = 0; x < gridWidth && matched; x++) {
                        for (int y = 0; y < gridHeight; y++) {
                            int subX = x - startX;
                            int subY = y - startY;

                            ItemStack supplied = resources[x][y];

                            if (subX < 0 || subY < 0
                                    || subX >= recipeWidth
                                    || subY >= recipeHeight) {
                                if (!supplied.isEmpty()) {
                                    matched = false;
                                    break;
                                }
                                continue;
                            }

                            int ingredientX = mirror
                                    ? recipeWidth - subX - 1
                                    : subX;

                            int ingredientIndex =
                                    ingredientX + subY * recipeWidth;

                            NonNullList<ItemStack> accepted =
                                    ingredients.get(ingredientIndex);

                            String oreName =
                                    ingredientIndex < oreDicts.size()
                                            ? oreDicts.get(ingredientIndex)
                                            : "";

                            if (accepted.isEmpty() && oreName.isEmpty()) {
                                if (!supplied.isEmpty()) {
                                    matched = false;
                                    break;
                                }
                                continue;
                            }

                            if (supplied.isEmpty()) {
                                matched = false;
                                break;
                            }

                            boolean ingredientMatched = false;

                            for (ItemStack required : accepted) {
                                if (ItemStackUtil.isCraftingEquivalent(
                                        required, supplied)) {
                                    ingredientMatched = true;
                                    break;
                                }
                            }

                            if (!ingredientMatched && !oreName.isEmpty()
                                    && ItemStackUtil.isCraftingEquivalent(
                                            ItemStack.EMPTY,
                                            supplied,
                                            oreName,
                                            false)) {
                                ingredientMatched = true;
                                matchedTags[x][y] = oreName;
                            }

                            if (!ingredientMatched) {
                                matched = false;
                                break;
                            }
                        }
                    }

                    if (matched) {
                        return matchedTags;
                    }
                }
            }
        }

        return null;
    }
    

    /**
     * Matches a descriptive shaped recipe against a crafting container.
     *
     * @return The matched ore-dictionary/tag grid, or null if the recipe
     *         does not match.
     */
    @Nullable
    public static String[][] matches(
            IDescriptiveRecipe recipe,
            CraftingContainer inventory) {

        int gridWidth = inventory.getWidth();
        int gridHeight = inventory.getHeight();

        if (recipe.getWidth() > gridWidth
                || recipe.getHeight() > gridHeight) {
            return null;
        }

        ItemStack[][] resources =
                new ItemStack[gridWidth][gridHeight];

        for (int x = 0; x < gridWidth; x++) {
            for (int y = 0; y < gridHeight; y++) {
                resources[x][y] =
                        inventory.getItem(x + y * gridWidth);
            }
        }

        return matches(
                recipe.getRawIngredients(),
                recipe.getOreDicts(),
                recipe.getWidth(),
                recipe.getHeight(),
                resources);
    }


    /**
     * Registers a shaped recipe using the legacy Forestry recipe declaration
     * format. The recipe is added to Minecraft's recipe manager on reload.
     */
    public static void addRecipe(String recipeName, Block block, Object... recipe) {
        addRecipe(recipeName, new ItemStack(block), recipe);
    }

    public static void addRecipe(String recipeName, Item item, Object... recipe) {
        addRecipe(recipeName, new ItemStack(item), recipe);
    }

    public static void addRecipe(
            String recipeName, ItemStack output, Object... recipe) {
        LegacyRecipeRegistry.addShaped(recipeName, output, recipe);
    }

    /**
     * Registers a shapeless recipe using legacy Item, Block, ItemStack and
     * OreDictionary-name ingredients.
     */
    public static void addShapelessRecipe(
            String recipeName, Item item, Object... ingredients) {
        addShapelessRecipe(recipeName, new ItemStack(item), ingredients);
    }

    public static void addShapelessRecipe(
            String recipeName, ItemStack output, Object... ingredients) {
        LegacyRecipeRegistry.addShapeless(recipeName, output, ingredients);
    }

    /**
     * Registers a furnace recipe. Legacy Forestry smelting recipes use the
     * vanilla furnace cooking time of 200 ticks.
     */
    public static void addSmelting(ItemStack input, Item output, float experience) {
        addSmelting(input, new ItemStack(output), experience);
    }

    public static void addSmelting(
            ItemStack input, ItemStack output, float experience) {
        LegacyRecipeRegistry.addSmelting(input, output, experience);
    }

    public static List<ShapedRecipeCustom> getDescriptiveRecipes() {
        return LegacyRecipeRegistry.getDescriptiveRecipes();
    }

}