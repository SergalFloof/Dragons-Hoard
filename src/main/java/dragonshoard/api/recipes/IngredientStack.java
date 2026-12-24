package dragonshoard.api.recipes;

import com.google.gson.JsonElement;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.CraftingHelper;

public final class IngredientStack {

    public final Ingredient ingredient;
    public final int count;

    public IngredientStack(Ingredient ingredient, int count) {
        this.ingredient = ingredient;
        this.count = count;
    }

    public IngredientStack(Ingredient ingredient) {
        this(ingredient, 1);
    }

    public static IngredientStack of(JsonElement json) {
        return new IngredientStack(CraftingHelper.getIngredient(json, false));
    }
}