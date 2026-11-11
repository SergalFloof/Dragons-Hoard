package dragonshoard.forestry.lepidopterology.genetics;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.lepidopterology.EnumFlutterType;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.api.lepidopterology.IButterflyGenome;
import dragonshoard.forestry.core.genetics.IGeneticDefinition;

public interface IButterflyDefinition extends IGeneticDefinition {
	@Override
	IButterflyGenome getGenome();

	@Override
	IButterfly getIndividual();

	ItemStack getMemberStack(EnumFlutterType flutterType);
}
