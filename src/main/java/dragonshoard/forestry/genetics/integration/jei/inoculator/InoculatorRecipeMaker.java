package dragonshoard.forestry.genetics.integration.jei.inoculator;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.api.genetics.IBreedingSystem;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.genetics.ISpeciesType;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.genetics.genetics.Engineering;
import dragonshoard.forestry.genetics.item.ItemSerum;
import dragonshoard.forestry.genetics.item.ItemSerumArray;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

public class InoculatorRecipeMaker {
	public static List<InoculatorRecipeWrapper> create() {
		List<InoculatorRecipeWrapper> recipes = new ArrayList<>();

		for (IBreedingSystem system : dragonshoard.binnie.GENETICS.getActiveSystems()) {
			ISpeciesRoot root = system.getSpeciesRoot();
			IChromosomeType speciesChromosomeType = root.getSpeciesChromosomeType();
			IAllele[] defaultTemplate = root.getDefaultTemplate();
			IIndividual individual = root.templateAsIndividual(defaultTemplate);
			for (ISpeciesType speciesType : system.getActiveTypes()) {
				if (system.isDNAManipulable(speciesType)) {
					ItemStack memberStack = root.getMemberStack(individual, speciesType);
					memberStack.setItemDamage(OreDictionary.WILDCARD_VALUE);

					IAllele species = defaultTemplate[speciesChromosomeType.ordinal()];
					ItemStack serum = ItemSerum.create(new Gene(species, speciesChromosomeType, root));
					serum.setItemDamage(0); // set fully charged

					recipes.add(new InoculatorRecipeWrapper(serum, memberStack));
					recipes.add(new SplicerRecipeWrapper(serum, memberStack));

					ItemStack serumArray = ItemSerumArray.create(new Gene(species, speciesChromosomeType, root));
					serumArray.setItemDamage(0); // set fully charged
					for (IChromosomeType chromosomeType : root.getKaryotype()) {
						if (chromosomeType != speciesChromosomeType) {
							IAllele allele = defaultTemplate[chromosomeType.ordinal()];
							Engineering.addGene(serumArray, new Gene(allele, chromosomeType, root));
						}
					}

					recipes.add(new InoculatorRecipeWrapper(serumArray, memberStack));
					recipes.add(new SplicerRecipeWrapper(serumArray, memberStack));
				}
			}
		}

		return recipes;
	}
}
