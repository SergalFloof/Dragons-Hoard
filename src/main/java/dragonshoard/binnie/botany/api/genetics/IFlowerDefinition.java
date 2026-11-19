package dragonshoard.binnie.botany.api.genetics;

import dragonshoard.forestry.core.genetics.IGeneticDefinition;
import net.minecraft.world.item.ItemStack;


public interface IFlowerDefinition extends IGeneticDefinition {
	@Override
	IFlowerGenome getGenome();

	@Override
	IFlower getIndividual();

	ItemStack getMemberStack(EnumFlowerStage flowerStage);
}
