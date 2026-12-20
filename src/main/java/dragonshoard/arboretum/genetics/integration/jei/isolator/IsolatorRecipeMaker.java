
package dragonshoard.arboretum.genetics.integration.jei.isolator;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.ISpeciesType;
import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.genetics.item.ItemSequence;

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
