package dragonshoard.forestry.core.genetics;

import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IGenome;
import dragonshoard.forestry.api.genetics.IIndividual;

public interface IGeneticDefinition {

	IAllele[] getTemplate();

	IGenome getGenome();

	IIndividual getIndividual();

}
