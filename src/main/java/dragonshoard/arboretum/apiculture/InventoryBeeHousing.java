
package dragonshoard.arboretum.apiculture;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.api.apiculture.IBeeHousingInventory;
import dragonshoard.arboretum.core.inventory.InventoryAdapterRestricted;
import dragonshoard.arboretum.core.utils.SlotUtil;
import dragonshoard.core.util.CoreInventoryUtil;

public class InventoryBeeHousing extends InventoryAdapterRestricted
        implements IBeeHousingInventory {

    public static final int SLOT_QUEEN = 0;
    public static final int SLOT_DRONE = 1;
    public static final int SLOT_PRODUCT_1 = 2;
    public static final int SLOT_PRODUCT_COUNT = 7;

    public InventoryBeeHousing(int size) {
        super(size, "Items");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        EnumBeeType beeType = BeeManager.beeRoot.getType(itemStack);

        if (slotIndex == SLOT_QUEEN) {
            return beeType == EnumBeeType.QUEEN
                    || beeType == EnumBeeType.PRINCESS;
        }

        if (slotIndex == SLOT_DRONE) {
            return beeType == EnumBeeType.DRONE;
        }

        return false;
    }

    @Override
    public boolean canExtractItem(
            int slotIndex, ItemStack itemStack, Direction side) {

        if (!super.canExtractItem(slotIndex, itemStack, side)) {
            return false;
        }

        return SlotUtil.isSlotInRange(
                slotIndex, SLOT_PRODUCT_1, SLOT_PRODUCT_COUNT);
    }

    @Override
    public final ItemStack getQueen() {
        return getStackInSlot(SLOT_QUEEN);
    }

    @Override
    public final ItemStack getDrone() {
        return getStackInSlot(SLOT_DRONE);
    }

    @Override
    public final void setQueen(ItemStack itemStack) {
        setInventorySlotContents(SLOT_QUEEN, itemStack);
    }

    @Override
    public final void setDrone(ItemStack itemStack) {
        setInventorySlotContents(SLOT_DRONE, itemStack);
    }

    @Override
    public final boolean addProduct(ItemStack product, boolean all) {
        return CoreInventoryUtil.tryAddStack(
                this,
                product,
                SLOT_PRODUCT_1,
                SLOT_PRODUCT_COUNT,
                all,
                true
        );
    }
}
