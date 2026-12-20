package dragonshoard.arboretum.lepidopterology.genetics;

import dragonshoard.arboretum.api.lepidopterology.EnumFlutterType;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.api.lepidopterology.IButterflyGenome;
import dragonshoard.arboretum.core.genetics.IGeneticDefinition;
import net.minecraft.world.item.ItemStack;

public interface IButterflyDefinition extends IGeneticDefinition {
	@Override
	IButterflyGenome getGenome();

	@Override
	IButterfly getIndividual();

	ItemStack getMemberStack(EnumFlutterType flutterType);
}
