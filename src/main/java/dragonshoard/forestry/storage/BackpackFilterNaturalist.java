package dragonshoard.forestry.storage;

import java.util.function.Predicate;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;

public class BackpackFilterNaturalist implements Predicate<ItemStack> {
	private final String speciesRootUid;

	public BackpackFilterNaturalist(String speciesRootUid) {
		this.speciesRootUid = speciesRootUid;
	}

	@Override
	public boolean test(ItemStack itemStack) {
		ISpeciesRoot speciesRoot = AlleleManager.alleleRegistry.getSpeciesRoot(speciesRootUid);
		return speciesRoot != null && speciesRoot.isMember(itemStack);
	}
}
