package dragonshoard.arboretum.core.genetics;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;

import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesDisplayHelper;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.ISpeciesType;
import net.minecraft.world.item.ItemStack;

public class SpeciesDisplayHelper implements ISpeciesDisplayHelper {
	private final Table<ISpeciesType, String, ItemStack> iconStacks = HashBasedTable.create();
	private final ISpeciesRoot root;

	public SpeciesDisplayHelper(ISpeciesRoot root) {
		this.root = root;
		ISpeciesType type = root.getIconType();
		for (IIndividual individual : root.getIndividualTemplates()) {
			ItemStack itemStack = root.getMemberStack(individual, type);
			iconStacks.put(type, individual.getGenome().getPrimary().getUID(), itemStack);
		}
	}

	@Override
	public ItemStack getDisplayStack(IAlleleSpecies species, ISpeciesType type) {
		ItemStack stack = iconStacks.get(type, species.getUID());
		if (stack == null) {
			stack = root.getMemberStack(species, type);
			iconStacks.put(type, species.getUID(), stack);
		}
		return stack;
	}

	@Override
	public ItemStack getDisplayStack(IAlleleSpecies species) {
		return getDisplayStack(species, root.getIconType());
	}
}
