package dragonshoard.forestry.apiculture.inventory;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.apiculture.multiblock.TileAlvearyHatchery;
import dragonshoard.forestry.core.inventory.InventoryAdapterTile;

import net.minecraft.world.item.ItemStack;

public class InventoryAlvearyHatchery
        extends InventoryAdapterTile<TileAlvearyHatchery> {

    public static final int[] SLOT_LARVAE = {0, 1, 2, 3, 4};

    public InventoryAlvearyHatchery(TileAlvearyHatchery hatchery) {
        super(hatchery, SLOT_LARVAE.length, "Hatchery");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        return slotIndex >= 0
                && slotIndex < SLOT_LARVAE.length
                && BeeManager.beeRoot.isMember(itemStack)
                && BeeManager.beeRoot.getType(itemStack) == EnumBeeType.LARVAE;
    }
}