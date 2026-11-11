package dragonshoard.forestry.arboriculture.genetics;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.core.genetics.IGeneticDefinition;

public interface ITreeDefinition extends IGeneticDefinition {
	@Override
	ITreeGenome getGenome();

	@Override
	ITree getIndividual();

	ItemStack getMemberStack(EnumGermlingType treeType);
}
