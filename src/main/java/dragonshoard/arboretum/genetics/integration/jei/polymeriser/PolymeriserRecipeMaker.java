
package dragonshoard.arboretum.genetics.integration.jei.polymeriser;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import dragonshoard.arboretum.genetics.modules.ModuleCore;

public class PolymeriserRecipeMaker {

    public static List<PolymeriserRecipeWrapper> create(
            IRecipeRegistration registration
    ) {
        List<PolymeriserRecipeWrapper> recipes = new ArrayList<>();

        List<Item> inputs = Arrays.asList(
                ModuleCore.itemSequencer,
                ModuleCore.itemSerum,
                ModuleCore.itemSerumArray
        );

        Collection<ItemStack> registeredStacks =
                registration.getIngredientManager()
                        .getAllIngredients(VanillaTypes.ITEM_STACK);

        for (Item item : inputs) {
            boolean found = false;

            for (ItemStack registeredStack : registeredStacks) {
                if (registeredStack.isEmpty()
                        || registeredStack.getItem() != item) {
                    continue;
                }

                ItemStack input = registeredStack.copy();
                input.setDamageValue(input.getMaxDamage());

                recipes.add(new PolymeriserRecipeWrapper(input));
                found = true;
            }

            // Keep the item represented if JEI has no registered subtype.
            if (!found) {
                ItemStack input = new ItemStack(item);
                input.setDamageValue(input.getMaxDamage());
                recipes.add(new PolymeriserRecipeWrapper(input));
            }
        }

        return recipes;
    }
}
