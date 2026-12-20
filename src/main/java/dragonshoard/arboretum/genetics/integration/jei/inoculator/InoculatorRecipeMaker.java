
package dragonshoard.arboretum.genetics.integration.jei.inoculator;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.ISpeciesType;
import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.genetics.genetics.Engineering;
import dragonshoard.arboretum.genetics.item.ItemSerum;
import dragonshoard.arboretum.genetics.item.ItemSerumArray;

public class InoculatorRecipeMaker {

    public static List<InoculatorRecipeWrapper> create() {
        List<InoculatorRecipeWrapper> recipes = new ArrayList<>();

        ManagerGenetics genetics =
                ForestryManagerBase.getManager(ManagerGenetics.class);

        for (IBreedingSystem system : genetics.getActiveSystems()) {
            ISpeciesRoot root = system.getSpeciesRoot();

            IChromosomeType speciesChromosomeType =
                    root.getSpeciesChromosomeType();

            IAllele[] defaultTemplate = root.getDefaultTemplate();

            IIndividual individual =
                    root.templateAsIndividual(defaultTemplate);

            for (ISpeciesType speciesType : system.getActiveTypes()) {
                if (!system.isDNAManipulable(speciesType)) {
                    continue;
                }

                ItemStack memberStack =
                        root.getMemberStack(individual, speciesType);

                IAllele species =
                        defaultTemplate[speciesChromosomeType.ordinal()];

                ItemStack serum = ItemSerum.create(
                        new Gene(species, speciesChromosomeType, root)
                );

                // Damage value 0 represents a fully charged serum.
                serum.setDamageValue(0);

                recipes.add(
                        new InoculatorRecipeWrapper(serum, memberStack)
                );

                recipes.add(
                        new SplicerRecipeWrapper(serum, memberStack)
                );

                ItemStack serumArray = ItemSerumArray.create(
                        new Gene(species, speciesChromosomeType, root)
                );

                // Damage value 0 represents a fully charged serum array.
                serumArray.setDamageValue(0);

                for (IChromosomeType chromosomeType : root.getKaryotype()) {
                    if (chromosomeType != speciesChromosomeType) {
                        IAllele allele =
                                defaultTemplate[chromosomeType.ordinal()];

                        Engineering.addGene(
                                serumArray,
                                new Gene(allele, chromosomeType, root)
                        );
                    }
                }

                recipes.add(
                        new InoculatorRecipeWrapper(serumArray, memberStack)
                );

                recipes.add(
                        new SplicerRecipeWrapper(serumArray, memberStack)
                );
            }
        }

        return recipes;
    }
}
