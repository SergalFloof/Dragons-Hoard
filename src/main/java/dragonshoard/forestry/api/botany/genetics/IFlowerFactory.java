package dragonshoard.forestry.api.botany.genetics;

import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IClassification;

import java.awt.Color;

public interface IFlowerFactory {
	IAlleleFlowerSpeciesBuilder createSpecies(String modId, String uid, String unlocalizedName, String authority, String unlocalizedDescription, boolean isDominant, IClassification branch, String binomial, IFlowerType flowerType);

	IFlowerMutationBuilder createMutation(IAlleleFlowerSpecies allele0, IAlleleFlowerSpecies allele1, IAllele[] result, int chance);

	IAlleleFlowerColor createFlowerColorAllele(String uid, int id, Color color, Color colorWilted, String name, String unlocalizedName, boolean isDominant);
}
