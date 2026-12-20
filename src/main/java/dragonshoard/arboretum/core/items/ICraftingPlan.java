package dragonshoard.arboretum.core.items;

import net.minecraft.world.item.ItemStack;

public interface ICraftingPlan {
	ItemStack planUsed(ItemStack plan, ItemStack result);
}
