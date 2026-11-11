package forestry.lepidopterology.genetics;

import net.minecraft.world.item.ItemStack;

import forestry.api.lepidopterology.EnumFlutterType;
import forestry.api.lepidopterology.IButterfly;
import forestry.api.lepidopterology.IButterflyGenome;
import forestry.core.genetics.IGeneticDefinition;

public interface IButterflyDefinition extends IGeneticDefinition {
	@Override
	IButterflyGenome getGenome();

	@Override
	IButterfly getIndividual();

	ItemStack getMemberStack(EnumFlutterType flutterType);
}
