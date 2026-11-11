package dragonshoard.forestry.api.genetics;

import java.util.List;
import java.util.Map;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * An ISpeciesPlugin provides methods that are used in the alyzer and database to display information about an
 * individual.
 */
@SideOnly(Side.CLIENT)
public interface IDatabasePlugin<I extends IIndividual> {

	/* ALYZER */
	List<String> getHints();

	IDatabaseTab[] getTabs();

	Map<String, ItemStack> getIndividualStacks();
}
