
package dragonshoard.arboretum.genetics.integration.jei.sequencer;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.genetics.item.ItemSequence;

public class SequencerRecipeMaker {

    public static List<SequencerRecipeWrapper> create() {
        List<SequencerRecipeWrapper> recipes = new ArrayList<>();

        Collection<ISpeciesRoot> roots =
                AlleleManager.alleleRegistry.getSpeciesRoot().values();

        for (ISpeciesRoot root : roots) {
            IChromosomeType speciesChromosomeType =
                    root.getSpeciesChromosomeType();
            IAllele[] defaultTemplate = root.getDefaultTemplate();

            IAllele species =
                    defaultTemplate[speciesChromosomeType.ordinal()];

            ItemStack filledSequence = ItemSequence.create(
                    new Gene(species, speciesChromosomeType, root),
                    false
            );

            recipes.add(new SequencerRecipeWrapper(filledSequence));

            ItemStack sequencedSequence = filledSequence.copy();
            sequencedSequence.setDamageValue(0);
            recipes.add(new SequencerRecipeWrapper(sequencedSequence));
        }

        return recipes;
    }
}
