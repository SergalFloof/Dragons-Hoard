package dragonshoard.arboretum.arboriculture.genetics;

import dragonshoard.arboretum.api.arboriculture.EnumGermlingType;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.core.genetics.IGeneticDefinition;
import net.minecraft.world.item.ItemStack;

public interface ITreeDefinition extends IGeneticDefinition {
	@Override
	ITreeGenome getGenome();

	@Override
	ITree getIndividual();

	ItemStack getMemberStack(EnumGermlingType treeType);
}
