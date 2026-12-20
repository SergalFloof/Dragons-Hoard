
package dragonshoard.arboretum.core.recipes;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.recipes.IForestryRecipe;
import dragonshoard.arboretum.core.utils.InventoryUtil;
import net.minecraft.core.NonNullList;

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
