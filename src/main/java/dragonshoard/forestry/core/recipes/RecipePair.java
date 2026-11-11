
package dragonshoard.forestry.core.recipes;

import javax.annotation.Nullable;

import net.minecraft.core.NonNullList;

import dragonshoard.forestry.api.recipes.IForestryRecipe;
import dragonshoard.forestry.core.utils.InventoryUtil;

public class RecipePair<R extends IForestryRecipe> {

    public static final RecipePair<?> EMPTY = new RecipePair<>(null, null);

    @Nullable
    private final R recipe;

    private final NonNullList<String> oreDictEntries;

    public RecipePair(@Nullable R recipe, @Nullable String[][] oreDictEntries) {
        this.recipe = recipe;
        this.oreDictEntries = InventoryUtil.getOreDictAsList(oreDictEntries);
    }

    public boolean isEmpty() {
        return recipe == null;
    }

    @Nullable
    public R getRecipe() {
        return recipe;
    }

    public NonNullList<String> getOreDictEntries() {
        return oreDictEntries;
    }
}
