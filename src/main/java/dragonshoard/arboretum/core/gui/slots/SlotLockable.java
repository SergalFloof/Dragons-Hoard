
package dragonshoard.arboretum.core.gui.slots;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class SlotLockable extends SlotForestry {

	private boolean locked;

	public SlotLockable(Container inventory, int slotIndex, int xPos, int yPos) {
		super(inventory, slotIndex, xPos, yPos);
	}

	public void lock() {
		this.locked = true;
		setCanAdjustPhantom(false);
		blockShift();
		setPhantom();
	}


	@Override
	public void onTake(Player player, ItemStack itemStack) {
		if (!locked) {
			super.onTake(player, itemStack);
		}
	}


	@Override
	public boolean mayPlace(ItemStack itemStack) {
		return !locked && super.mayPlace(itemStack);
	}

	@Override
	public ItemStack remove(int amount) {
		if (!locked) {
			return super.remove(amount);
		}
		return ItemStack.EMPTY;
	}
}
