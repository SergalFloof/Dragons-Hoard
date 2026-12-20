
package dragonshoard.arboretum.core.utils;

import dragonshoard.arboretum.registration.LegacyRecipeRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class RecipeUtil {

    private final String modId;

    public RecipeUtil(String modId) {
        this.modId = modId;
    }

    public void addRecipe(
            String recipeName,
            Block block,
            Object... ingredients
    ) {
        addRecipe(recipeName, new ItemStack(block), ingredients);
    }

    public void addRecipe(
            String recipeName,
            Item item,
            Object... ingredients
    ) {
        addRecipe(recipeName, new ItemStack(item), ingredients);
    }

    public void addRecipe(
            String recipeName,
            ItemStack itemStack,
            Object... ingredients
    ) {
        LegacyRecipeRegistry.addShaped(
                getRecipeName(recipeName),
                itemStack,
                ingredients
        );
    }

    public void addShapelessRecipe(
            String recipeName,
            ItemStack itemStack,
            Object... ingredients
    ) {
        LegacyRecipeRegistry.addShapeless(
                getRecipeName(recipeName),
                itemStack,
                ingredients
        );
    }

    public void addShapelessRecipe(
            String recipeName,
            Item item,
            Object... ingredients
    ) {
        addShapelessRecipe(
                recipeName,
                new ItemStack(item),
                ingredients
        );
    }

    private String getRecipeName(String recipeName) {
        return modId + ":" + recipeName;
    }
}
