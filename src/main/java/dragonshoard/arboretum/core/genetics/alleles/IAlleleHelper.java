package dragonshoard.arboretum.core.genetics.alleles;

import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;

public interface IAlleleHelper {

	<T extends Enum<T> & IChromosomeType> void set(IAllele[] alleles, T chromosomeType, IAllele allele);

	<T extends Enum<T> & IChromosomeType> void set(IAllele[] alleles, T chromosomeType, IAlleleValue value);

	<T extends Enum<T> & IChromosomeType> void set(IAllele[] alleles, T chromosomeType, boolean value);

	<T extends Enum<T> & IChromosomeType> void set(IAllele[] alleles, T chromosomeType, int value);

}
