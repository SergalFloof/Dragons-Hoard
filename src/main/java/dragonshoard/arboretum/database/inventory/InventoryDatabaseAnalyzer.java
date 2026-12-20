package dragonshoard.arboretum.database.inventory;

import dragonshoard.arboretum.apiculture.ModuleApiculture;
import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import dragonshoard.arboretum.database.tiles.TileDatabase;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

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
