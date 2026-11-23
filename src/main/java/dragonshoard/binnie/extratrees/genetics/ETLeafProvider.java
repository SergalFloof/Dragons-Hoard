package dragonshoard.binnie.extratrees.genetics;

import dragonshoard.binnie.extratrees.modules.ModuleWood;
import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ILeafProvider;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class ETLeafProvider implements ILeafProvider {
	@Nullable
	private IAlleleTreeSpecies treeSpecies;

	@Override
	public void init(IAlleleTreeSpecies treeSpecies) {
		this.treeSpecies = treeSpecies;
	}

	@Override
	public ItemStack getDecorativeLeaves() {
		IAllele species;
		if (treeSpecies == null) {
			species = TreeDefinition.Oak.getTemplate()[EnumTreeChromosome.SPECIES.ordinal()];
		} else {
			species = treeSpecies;
		}
		return ModuleWood.getDecorativeLeaves(species.getUID());
	}
}
