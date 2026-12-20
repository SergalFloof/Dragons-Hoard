package dragonshoard.arboretum.book.gui.elements;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.gui.GuiElementAlignment;
import dragonshoard.arboretum.book.gui.GuiForesterBook;
import dragonshoard.arboretum.core.gui.elements.IngredientElement;
import dragonshoard.core.client.gui.Drawable;

@OnlyIn(Dist.CLIENT)
public class CraftingElement extends SelectionElement<Recipe<?>> {
    private static final Drawable CRAFTING_GRID =
            new Drawable(GuiForesterBook.TEXTURE, 158, 181, 98, 58);

    public CraftingElement(int xPos, int yPos, Recipe<?>[] recipes) {
        super(xPos, yPos, 98, 62, recipes, 2);

        setAlign(GuiElementAlignment.TOP_CENTER);
        drawable(0, 2, CRAFTING_GRID);
        add(selectedElement);
        setIndex(0);
    }

    @Override
    protected void onIndexUpdate(int index, Recipe<?> recipe) {
        NonNullList<Ingredient> ingredients = recipe.getIngredients();

        // Output
        selectedElement.item(
                81,
                21,
                recipe.getResultItem(RegistryAccess.EMPTY)
        );

        // Crafting grid
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                int ingredientIndex = y * 3 + x;

                if (ingredientIndex >= ingredients.size()) {
                    continue;
                }

                Ingredient ingredient = ingredients.get(ingredientIndex);

                selectedElement.add(new IngredientElement(
                        1 + x * 20,
                        1 + y * 20,
                        ingredient
                ));
            }
        }
    }
}