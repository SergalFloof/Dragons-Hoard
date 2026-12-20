package dragonshoard.arboretum.arboriculture.genetics;


import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.api.arboriculture.ITreeMutation;
import dragonshoard.arboretum.api.arboriculture.ITreeMutationBuilder;
import dragonshoard.arboretum.api.arboriculture.ITreeRoot;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.climate.ClimateManager;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.core.genetics.mutations.Mutation;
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
