package forestry.database.inventory;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import forestry.apiculture.ModuleApiculture;
import forestry.core.inventory.InventoryAdapterTile;
import forestry.database.tiles.TileDatabase;
import forestry.modules.ForestryModuleUids;
import forestry.modules.ModuleHelper;
import forestry.registration.ItemRegistration;

public class InventoryDatabaseAnalyzer extends InventoryAdapterTile<TileDatabase> {
	public static final int SLOT_ENERGY = 0;

	public InventoryDatabaseAnalyzer(TileDatabase database) {
		super(database, 1, "AnalyzerItems");
	}

	public static boolean isAlyzingFuel(ItemStack itemstack) {
		if (itemstack.isEmpty()) {
			return false;
		}

		if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
			ItemRegistration beeItems = ModuleApiculture.getItems();

			Item item = itemstack.getItem();
			return beeItems.HONEY_DROP.get() == item || beeItems.HONEYDEW.get() == item;
		}

		return false;
	}

	@Override
	public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
		return isAlyzingFuel(itemStack);
	}
}
