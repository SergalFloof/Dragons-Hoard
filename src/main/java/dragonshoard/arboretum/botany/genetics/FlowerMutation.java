package dragonshoard.arboretum.botany.genetics;


import dragonshoard.arboretum.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.arboretum.api.botany.genetics.IFlowerGenome;
import dragonshoard.arboretum.api.botany.genetics.IFlowerMutation;
import dragonshoard.arboretum.api.botany.genetics.IFlowerMutationBuilder;
import dragonshoard.arboretum.api.botany.genetics.IFlowerRoot;
import dragonshoard.arboretum.api.climate.ClimateManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.botany.core.BotanyCore;
import dragonshoard.arboretum.core.genetics.mutations.Mutation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;


public class FlowerMutation extends Mutation implements IFlowerMutation, IFlowerMutationBuilder {
	public FlowerMutation(IAlleleFlowerSpecies allele0, IAlleleFlowerSpecies allele1, IAllele[] template, int chance) {
		super(allele0, allele1, template, chance);
	}

	@Override
	public IFlowerRoot getRoot() {
		return BotanyCore.getFlowerRoot();
	}

	@Override
	public IMutation build() {
		return this;
	}

	@Override
	public float getChance(Level level, BlockPos pos, IAlleleFlowerSpecies allele0, IAlleleFlowerSpecies allele1, IFlowerGenome genome0, IFlowerGenome genome1) {
		float processedChance = getChance(level, pos, allele0, allele1, genome0, genome1, ClimateManager.climateRoot.getDefaultClimate(level, pos));
		if (processedChance <= 0) {
			return 0;
		}
		return processedChance;
	}
}
