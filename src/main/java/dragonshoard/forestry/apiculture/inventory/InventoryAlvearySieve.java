
package dragonshoard.forestry.apiculture.inventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.apiculture.multiblock.TileAlvearySieve;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.inventory.InventoryAdapterTile;
import dragonshoard.forestry.core.inventory.watchers.ISlotPickupWatcher;
import dragonshoard.forestry.core.utils.ItemStackUtil;

public class InventoryAlvearySieve
        extends InventoryAdapterTile<TileAlvearySieve>
        implements ISlotPickupWatcher {

    public static final int SLOT_POLLEN_1 = 0;
    public static final int SLOTS_POLLEN_COUNT = 4;
    public static final int SLOT_SIEVE = 4;

    public InventoryAlvearySieve(TileAlvearySieve alvearySieve) {
        super(alvearySieve, 5, "Items", 1);
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        return ItemStackUtil.isIdenticalItem(
                ModuleCore.getItems().craftingMaterial.getWovenSilk(),
                itemStack);
    }

    public boolean canStorePollen() {
        if (getStackInSlot(SLOT_SIEVE).isEmpty()) {
            return false;
        }

        for (int i = SLOT_POLLEN_1;
                i < SLOT_POLLEN_1 + SLOTS_POLLEN_COUNT; i++) {
            if (getStackInSlot(i).isEmpty()) {
                return true;
            }
        }

        return false;
    }

    public void storePollenStack(ItemStack itemStack) {
        for (int i = SLOT_POLLEN_1;
                i < SLOT_POLLEN_1 + SLOTS_POLLEN_COUNT; i++) {
            if (getStackInSlot(i).isEmpty()) {
                setInventorySlotContents(i, itemStack);
                return;
            }
        }
    }

    /* ISlotPickupWatcher */

    @Override
    public void onTake(int slotIndex, Player player) {
        if (slotIndex == SLOT_SIEVE) {
            for (int i = SLOT_POLLEN_1;
                    i < SLOT_POLLEN_1 + SLOTS_POLLEN_COUNT; i++) {
                setInventorySlotContents(i, ItemStack.EMPTY);
            }
        } else {
            setInventorySlotContents(SLOT_SIEVE, ItemStack.EMPTY);
        }
    }
}
