package dragonshoard.forestry.arboriculture.genetics;


import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.ITreeMutation;
import dragonshoard.forestry.api.arboriculture.ITreeMutationBuilder;
import dragonshoard.forestry.api.arboriculture.ITreeRoot;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.climate.ClimateManager;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.core.genetics.mutations.Mutation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class TreeMutation extends Mutation implements ITreeMutation, ITreeMutationBuilder {

	public TreeMutation(IAlleleTreeSpecies allele0, IAlleleTreeSpecies allele1, IAllele[] template, int chance) {
		super(allele0, allele1, template, chance);
	}

	@Override
	public ITreeMutation build() {
		return this;
	}

	@Override
	public ITreeRoot getRoot() {
		return TreeManager.treeRoot;
	}

	@Override
	public float getChance(Level level, BlockPos pos, IAlleleTreeSpecies allele0, IAlleleTreeSpecies allele1, ITreeGenome genome0, ITreeGenome genome1) {
		float processedChance = super.getChance(level, pos, allele0, allele1, genome0, genome1, ClimateManager.climateRoot.getDefaultClimate(level, pos));
		if (processedChance <= 0) {
			return 0;
		}

		processedChance *= getRoot().getTreekeepingMode(level).getMutationModifier(genome0, genome1, 1f);

		return processedChance;
	}

}
