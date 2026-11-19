package dragonshoard.binnie.botany.genetics;

import dragonshoard.binnie.botany.api.genetics.IAlleleFlowerSpecies;
import dragonshoard.binnie.botany.api.genetics.IFlowerGenome;
import dragonshoard.binnie.botany.api.genetics.IFlowerMutation;
import dragonshoard.binnie.botany.api.genetics.IFlowerMutationBuilder;
import dragonshoard.binnie.botany.api.genetics.IFlowerRoot;
import dragonshoard.binnie.botany.core.BotanyCore;
import dragonshoard.forestry.api.climate.ClimateManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.core.genetics.mutations.Mutation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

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
	public float getChance(World world, BlockPos pos, IAlleleFlowerSpecies allele0, IAlleleFlowerSpecies allele1, IFlowerGenome genome0, IFlowerGenome genome1) {
		float processedChance = getChance(world, pos, allele0, allele1, genome0, genome1, ClimateManager.climateRoot.getDefaultClimate(world, pos));
		if (processedChance <= 0) {
			return 0;
		}
		return processedChance;
	}
}
