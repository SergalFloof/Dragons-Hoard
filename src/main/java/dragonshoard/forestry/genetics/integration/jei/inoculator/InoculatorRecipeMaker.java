
package dragonshoard.forestry.genetics.integration.jei.inoculator;

import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.genetics.ISpeciesType;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.genetics.genetics.Engineering;
import dragonshoard.forestry.genetics.item.ItemSerum;
import dragonshoard.forestry.genetics.item.ItemSerumArray;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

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
