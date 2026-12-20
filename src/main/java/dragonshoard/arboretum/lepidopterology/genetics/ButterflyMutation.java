package dragonshoard.arboretum.lepidopterology.genetics;



import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.IButterflyMutation;
import dragonshoard.arboretum.api.lepidopterology.IButterflyMutationBuilder;
import dragonshoard.arboretum.api.lepidopterology.IButterflyNursery;
import dragonshoard.arboretum.core.genetics.mutations.Mutation;
import net.minecraft.world.level.Level;

public class ButterflyMutation extends Mutation implements IButterflyMutation, IButterflyMutationBuilder {

	protected ButterflyMutation(IAlleleSpecies species0, IAlleleSpecies species1, IAllele[] template, int chance) {
		super(species0, species1, template, chance);
	}

	@Override
	public IButterflyMutation build() {
		return this;
	}

	@Override
	public float getChance(Level world, IButterflyNursery housing, IAllele allele0, IAllele allele1, IGenome genome0, IGenome genome1) {
		float processedChance = super.getChance(world, housing.getCoordinates(), allele0, allele1, genome0, genome1, housing);
		if (processedChance <= 0) {
			return 0;
		}
		return processedChance;
	}

	@Override
	public ISpeciesRoot getRoot() {
		return ButterflyManager.butterflyRoot;
	}

}
