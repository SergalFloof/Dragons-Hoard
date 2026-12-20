package dragonshoard.arboretum.apiculture.inventory;

import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearySwarmer;
import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import dragonshoard.core.util.CoreItemStackUtil;

public class InventorySwarmer extends InventoryAdapterTile<TileAlvearySwarmer> {
	public InventorySwarmer(TileAlvearySwarmer alvearySwarmer) {
		super(alvearySwarmer, 4, "SwarmInv");
	}

	@Override
	public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
		return CoreItemStackUtil.containsItemStack(BeeManager.inducers.keySet(), itemStack);
	}
}
