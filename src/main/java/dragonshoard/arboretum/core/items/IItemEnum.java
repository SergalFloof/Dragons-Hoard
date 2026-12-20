package dragonshoard.arboretum.core.items;

import net.minecraft.world.item.ItemStack;

public interface IItemEnum {
	boolean isActive();

	String getDisplayName(ItemStack stack);

	int ordinal();

	ItemStack get(int amount);

	String name();
}
