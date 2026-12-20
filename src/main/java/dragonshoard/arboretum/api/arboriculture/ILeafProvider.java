package dragonshoard.arboretum.api.arboriculture;

import net.minecraft.world.item.ItemStack;

public interface ILeafProvider {

	void init(IAlleleTreeSpecies treeSpecies);

	ItemStack getDecorativeLeaves();

}