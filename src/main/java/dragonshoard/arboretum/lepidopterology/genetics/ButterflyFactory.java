package dragonshoard.arboretum.lepidopterology.genetics;

import java.awt.Color;

import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflySpeciesBuilder;
import dragonshoard.arboretum.api.lepidopterology.IButterflyFactory;
import dragonshoard.arboretum.lepidopterology.genetics.alleles.AlleleButterflySpecies;

public class ButterflyFactory implements IButterflyFactory {
	@Override
	public IAlleleButterflySpeciesBuilder createSpecies(String uid, String unlocalizedName, String authority, String unlocalizedDescription, String modID, String texturePath, boolean isDominant, IClassification branch, String binomial, Color serumColour) {
		return new AlleleButterflySpecies(uid, unlocalizedName, authority, unlocalizedDescription, modID, texturePath, isDominant, branch, binomial, serumColour);
	}
}
