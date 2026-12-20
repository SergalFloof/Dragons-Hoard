package dragonshoard.arboretum.api.farming;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;

public interface IFarmInventory {
	boolean hasResources(NonNullList<ItemStack> resources);

	void removeResources(NonNullList<ItemStack> resources);

	boolean acceptsAsGermling(ItemStack itemstack);

	boolean acceptsAsResource(ItemStack itemstack);

	boolean acceptsAsFertilizer(ItemStack itemstack);

	Container getProductInventory();

	Container getGermlingsInventory();

	Container getResourcesInventory();

	Container getFertilizerInventory();
}