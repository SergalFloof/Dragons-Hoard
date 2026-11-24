
package dragonshoard.forestry.genetics.integration.jei.genepool;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.genetics.ISpeciesType;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class GenepoolRecipeMaker {

    public static List<GenepoolRecipeWrapper> create() {
        List<GenepoolRecipeWrapper> recipes = new ArrayList<>();

        Collection<ISpeciesRoot> roots =
                AlleleManager.alleleRegistry.getSpeciesRoot().values();

        for (ISpeciesRoot root : roots) {
            ISpeciesType[] speciesTypes =
                    root.getIconType().getClass().getEnumConstants();

            IAllele[] defaultTemplate = root.getDefaultTemplate();
            IIndividual individual =
                    root.templateAsIndividual(defaultTemplate);

            for (ISpeciesType speciesType : speciesTypes) {
                ItemStack memberStack =
                        root.getMemberStack(individual, speciesType);

                recipes.add(new GenepoolRecipeWrapper(memberStack));
            }
        }

        return recipes;
    }
}
