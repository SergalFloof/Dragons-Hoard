package dragonshoard.arboretum.api.genetics;

import java.util.List;
import java.util.Map;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * An ISpeciesPlugin provides methods that are used in the alyzer and database to display information about an
 * individual.
 */
@OnlyIn(Dist.CLIENT)
public interface IDatabasePlugin<I extends IIndividual> {

	/* ALYZER */
	List<String> getHints();

	IDatabaseTab[] getTabs();

	Map<String, ItemStack> getIndividualStacks();
}
