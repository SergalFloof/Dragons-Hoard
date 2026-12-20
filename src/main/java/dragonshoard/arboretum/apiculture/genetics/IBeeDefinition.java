package dragonshoard.arboretum.apiculture.genetics;

import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.core.genetics.IGeneticDefinition;
import net.minecraft.world.item.ItemStack;

public interface IBeeDefinition extends IGeneticDefinition {
	@Override
	IBeeGenome getGenome();

	@Override
	IBee getIndividual();

	ItemStack getMemberStack(EnumBeeType beeType);
}
