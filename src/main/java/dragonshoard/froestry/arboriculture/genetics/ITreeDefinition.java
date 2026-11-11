package forestry.arboriculture.genetics;

import net.minecraft.world.item.ItemStack;

import forestry.api.arboriculture.EnumGermlingType;
import forestry.api.arboriculture.ITree;
import forestry.api.arboriculture.ITreeGenome;
import forestry.core.genetics.IGeneticDefinition;

public interface ITreeDefinition extends IGeneticDefinition {
	@Override
	ITreeGenome getGenome();

	@Override
	ITree getIndividual();

	ItemStack getMemberStack(EnumGermlingType treeType);
}
