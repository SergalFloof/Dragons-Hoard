
package dragonshoard.forestry.factory.inventory;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.inventory.InventoryAdapterTile;
import dragonshoard.forestry.core.utils.SlotUtil;
import dragonshoard.forestry.factory.recipes.CentrifugeRecipeManager;
import dragonshoard.forestry.factory.tiles.TileCentrifuge;

public class InventoryCentrifuge extends InventoryAdapterTile<TileCentrifuge> {

    public static final int SLOT_RESOURCE = 0;
    public static final int SLOT_PRODUCT_1 = 1;
    public static final int SLOT_PRODUCT_COUNT = 9;

    public InventoryCentrifuge(TileCentrifuge centrifuge) {
        super(centrifuge, 10, "Items");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        return slotIndex == SLOT_RESOURCE
                && CentrifugeRecipeManager.findMatchingRecipe(itemStack) != null;
    }

    @Override
    public boolean canExtractItem(
            int slotIndex,
            ItemStack itemStack,
            Direction side
    ) {
        return SlotUtil.isSlotInRange(
                slotIndex,
                SLOT_PRODUCT_1,
                SLOT_PRODUCT_COUNT
        );
    }
}
