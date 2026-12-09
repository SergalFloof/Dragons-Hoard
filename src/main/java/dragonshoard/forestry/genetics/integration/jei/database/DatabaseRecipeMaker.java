
package dragonshoard.forestry.genetics.integration.jei.database;

import dragonshoard.forestry.genetics.item.GeneticsItems;
import dragonshoard.forestry.genetics.item.ItemSerum;
import dragonshoard.forestry.genetics.item.ItemSerumArray;
import dragonshoard.forestry.genetics.modules.ModuleCore;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class DatabaseRecipeMaker {

    public static List<DatabaseRecipeWrapper> create() {
        List<DatabaseRecipeWrapper> recipes = new ArrayList<>();

        // Empty serum to fully charged gene serum.
        ItemStack emptySerum = GeneticsItems.EMPTY_SERUM.get(1);

        List<ItemStack> serumVariants = new ArrayList<>();
        ((ItemSerum) ModuleCore.itemSerum).addCreativeVariants(serumVariants);

        for (int i = 0; i < serumVariants.size(); i++) {
            ItemStack result = serumVariants.get(i).copy();
            result.setDamageValue(0);
            serumVariants.set(i, result);
        
        }

        recipes.add(new DatabaseRecipeWrapper(emptySerum, serumVariants));

        // Empty genome array to fully charged gene serum array.
        ItemStack emptySerumArray = GeneticsItems.EMPTY_GENOME.get(1);

        List<ItemStack> serumArrayVariants = new ArrayList<>();
        ((ItemSerumArray) ModuleCore.itemSerumArray)
                .addCreativeVariants(serumArrayVariants);

        for (int i = 0; i < serumArrayVariants.size(); i++) {
            ItemStack result = serumArrayVariants.get(i).copy();
            result.setDamageValue(0);
            serumArrayVariants.set(i, result);
        }

        recipes.add(new DatabaseRecipeWrapper(
                emptySerumArray,
                serumArrayVariants
        ));

        return recipes;
    }
}
