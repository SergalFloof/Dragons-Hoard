package dragonshoard.forestry.botany.genetics;


import dragonshoard.forestry.api.botany.BotanyAPI;
import dragonshoard.forestry.api.botany.genetics.IAlleleFlowerColor;
import dragonshoard.forestry.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.forestry.api.botany.genetics.IAlleleFlowerSpeciesBuilder;
import dragonshoard.forestry.api.botany.genetics.IFlowerFactory;
import dragonshoard.forestry.api.botany.genetics.IFlowerMutationBuilder;
import dragonshoard.forestry.api.botany.genetics.IFlowerType;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IClassification;
import dragonshoard.forestry.botany.genetics.allele.AlleleFlowerSpecies;
import dragonshoard.forestry.botany.models.FlowerSpriteManager;

import java.awt.Color;

public class FlowerFactory implements IFlowerFactory {
	@Override
	public IAlleleFlowerSpeciesBuilder createSpecies(String modId, String uid, String unlocalizedName, String authority, String unlocalizedDescription, boolean isDominant, IClassification branch, String binomial, IFlowerType flowerType) {
		FlowerSpriteManager.initSprites(flowerType);
		return new AlleleFlowerSpecies(modId, uid, unlocalizedName, authority, unlocalizedDescription, isDominant, branch, binomial, flowerType);
	}

	@Override
	public IFlowerMutationBuilder createMutation(IAlleleFlowerSpecies allele0, IAlleleFlowerSpecies allele1, IAllele[] result, int chance) {
		FlowerMutation mutation = new FlowerMutation(allele0, allele1, result, chance);
		BotanyAPI.flowerRoot.registerMutation(mutation);
		return mutation;
	}

	@Override
	public IAlleleFlowerColor createFlowerColorAllele(String uid, int id, Color color, Color colorWilted, String name, String unlocalizedName, boolean isDominant) {
		return new AlleleFlowerColor(uid, id, color, colorWilted, name, unlocalizedName, isDominant);
	}
}
