package dragonshoard.arboretum.core.genetics;

import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;

public interface IGeneticDefinition {

	IAllele[] getTemplate();

	IGenome getGenome();

	IIndividual getIndividual();

}
