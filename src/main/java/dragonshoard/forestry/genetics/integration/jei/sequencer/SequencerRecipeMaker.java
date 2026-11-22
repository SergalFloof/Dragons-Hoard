package dragonshoard.forestry.genetics.integration.jei.sequencer;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.genetics.item.ItemSequence;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class SequencerRecipeMaker {
	public static List<SequencerRecipeWrapper> create() {
		List<SequencerRecipeWrapper> recipes = new ArrayList<>();

		Collection<ISpeciesRoot> roots = AlleleManager.alleleRegistry.getSpeciesRoot().values();
		for (ISpeciesRoot root : roots) {
			IChromosomeType speciesChromosomeType = root.getSpeciesChromosomeType();
			IAllele[] defaultTemplate = root.getDefaultTemplate();

			IAllele species = defaultTemplate[speciesChromosomeType.ordinal()];
			ItemStack filledSequence = ItemSequence.create(new Gene(species, speciesChromosomeType, root), false);
			recipes.add(new SequencerRecipeWrapper(filledSequence));

			filledSequence = filledSequence.copy();
			filledSequence.setItemDamage(0);
			recipes.add(new SequencerRecipeWrapper(filledSequence));
		}
		return recipes;
	}
}
