package dragonshoard.forestry.core.utils.datastructures;

import net.minecraft.world.item.ItemStack;

public class UniqueItemStackSet extends ItemStackSet {
	@Override
	public boolean add(final ItemStack e) {
		return !e.isEmpty() && this.getExisting(e).isEmpty() && this.itemStacks.add(e.copy());
	}

	@Override
	public boolean remove(final Object o) {
		if (this.contains(o)) {
			final ItemStack r = (ItemStack) o;
			final ItemStack existing = this.getExisting(r);
			this.itemStacks.remove(existing);
		}
		return false;
	}
}
