
package dragonshoard.forestry.genetics.integration.jei.isolator;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.genetics.ISpeciesType;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.genetics.item.ItemSequence;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class IsolatorRecipeMaker {

    public static List<IsolatorRecipeWrapper> create() {
        List<IsolatorRecipeWrapper> recipes = new ArrayList<>();

        Collection<ISpeciesRoot> roots =
                AlleleManager.alleleRegistry.getSpeciesRoot().values();

        for (ISpeciesRoot root : roots) {
            ISpeciesType[] speciesTypes =
                    root.getIconType().getClass().getEnumConstants();

            IChromosomeType speciesChromosomeType =
                    root.getSpeciesChromosomeType();

            IAllele[] defaultTemplate = root.getDefaultTemplate();
            IIndividual individual =
                    root.templateAsIndividual(defaultTemplate);

            IAllele species =
                    defaultTemplate[speciesChromosomeType.ordinal()];

            ItemStack filledSequence = ItemSequence.create(
                    new Gene(species, speciesChromosomeType, root),
                    false
            );

            for (ISpeciesType speciesType : speciesTypes) {
                ItemStack memberStack =
                        root.getMemberStack(individual, speciesType);

                recipes.add(
                        new IsolatorRecipeWrapper(memberStack, filledSequence)
                );
            }
        }

        return recipes;
    }
}
