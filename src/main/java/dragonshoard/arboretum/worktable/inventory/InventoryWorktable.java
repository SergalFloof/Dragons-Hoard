package dragonshoard.arboretum.worktable.inventory;

import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import dragonshoard.arboretum.core.utils.SlotUtil;
import dragonshoard.arboretum.worktable.tiles.TileWorktable;
import net.minecraft.world.item.ItemStack;

public class InventoryWorktable extends InventoryAdapterTile<TileWorktable> {
	public final static short SLOT_INVENTORY_1 = 0;
	public final static short SLOT_INVENTORY_COUNT = 18;

	public InventoryWorktable(TileWorktable worktable) {
		super(worktable, 18, "Items");
	}

	@Override
	public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
		return SlotUtil.isSlotInRange(slotIndex, SLOT_INVENTORY_1, SLOT_INVENTORY_COUNT);
	}
}
