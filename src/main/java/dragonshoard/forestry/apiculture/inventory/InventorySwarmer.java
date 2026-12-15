package dragonshoard.forestry.apiculture.inventory;

import net.minecraft.world.item.ItemStack;
import dragonshoard.core.util.CoreItemStackUtil;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.apiculture.multiblock.TileAlvearySwarmer;
import dragonshoard.forestry.core.inventory.InventoryAdapterTile;

public class InventorySwarmer extends InventoryAdapterTile<TileAlvearySwarmer> {
	public InventorySwarmer(TileAlvearySwarmer alvearySwarmer) {
		super(alvearySwarmer, 4, "SwarmInv");
	}

	@Override
	public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
		return CoreItemStackUtil.containsItemStack(BeeManager.inducers.keySet(), itemStack);
	}
}
