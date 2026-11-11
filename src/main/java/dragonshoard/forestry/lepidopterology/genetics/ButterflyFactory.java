package dragonshoard.forestry.lepidopterology.genetics;

import java.awt.Color;

import dragonshoard.forestry.api.genetics.IClassification;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflySpeciesBuilder;
import dragonshoard.forestry.api.lepidopterology.IButterflyFactory;
import dragonshoard.forestry.lepidopterology.genetics.alleles.AlleleButterflySpecies;

public class ButterflyFactory implements IButterflyFactory {
	@Override
	public IAlleleButterflySpeciesBuilder createSpecies(String uid, String unlocalizedName, String authority, String unlocalizedDescription, String modID, String texturePath, boolean isDominant, IClassification branch, String binomial, Color serumColour) {
		return new AlleleButterflySpecies(uid, unlocalizedName, authority, unlocalizedDescription, modID, texturePath, isDominant, branch, binomial, serumColour);
	}
}
