
package dragonshoard.forestry.genetics.recipes;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.genetics.item.GeneticsItems;

import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.level.Level;

import net.minecraft.core.registries.Registries;

public class RegistryRecipe extends ShapedRecipe {

    private static final TagKey<Item> DATABASE_TAG =
            TagKey.create(
                    Registries.ITEM,
                    new ResourceLocation("forge", "binnie_database")
            );

    private static final ResourceLocation RECIPE_ID =
            new ResourceLocation(
                    Constants.GENETICS_MOD_ID,
                    "registry"
            );

    public static RegistryRecipe create(
            final Item registry,
            final Item itemGenetics
    ) {
        NonNullList<Ingredient> ingredients =
                NonNullList.withSize(9, Ingredient.EMPTY);

        Ingredient database = Ingredient.of(DATABASE_TAG);

        ingredients.set(1, database);
        ingredients.set(3, database);
        ingredients.set(4, Ingredient.of(
                GeneticsItems.IntegratedCircuit.get(itemGenetics, 1)
        ));
        ingredients.set(5, database);
        ingredients.set(7, database);

        return new RegistryRecipe(
                ingredients,
                new ItemStack(registry)
        );
    }

    private RegistryRecipe(
            final NonNullList<Ingredient> ingredients,
            final ItemStack result
    ) {
        super(
                RECIPE_ID,
                "",
                CraftingBookCategory.MISC,
                3,
                3,
                ingredients,
                result
        );
    }

    @Override
    public boolean matches(
            final CraftingContainer inventory,
            final Level level
    ) {
        if (!super.matches(inventory, level)) {
            return false;
        }

        int distinctDatabaseCount = Math.min(
                (int) BuiltInRegistries.ITEM.getTagOrEmpty(DATABASE_TAG)
                        .spliterator()
                        .getExactSizeIfKnown(),
                4
        
        );

        NonNullList<ItemStack> databases = NonNullList.create();

        databases.add(inventory.getItem(3));
        databases.add(inventory.getItem(1));
        databases.add(inventory.getItem(5));
        databases.add(inventory.getItem(7));

        databases = ItemStackUtil.condenseStacks(databases);

        return databases.size() >= distinctDatabaseCount;
    }
}
