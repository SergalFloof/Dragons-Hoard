package dragonshoard.forestry.apiculture.genetics;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.core.genetics.IGeneticDefinition;

public interface IBeeDefinition extends IGeneticDefinition {
	@Override
	IBeeGenome getGenome();

	@Override
	IBee getIndividual();

	ItemStack getMemberStack(EnumBeeType beeType);
}
