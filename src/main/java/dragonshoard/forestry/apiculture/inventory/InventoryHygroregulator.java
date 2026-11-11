
package dragonshoard.forestry.apiculture.inventory;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

import dragonshoard.forestry.apiculture.multiblock.TileAlvearyHygroregulator;
import dragonshoard.forestry.core.inventory.InventoryAdapterTile;

public class InventoryHygroregulator
        extends InventoryAdapterTile<TileAlvearyHygroregulator> {

    public static final short SLOT_INPUT = 0;

    public InventoryHygroregulator(
            TileAlvearyHygroregulator alvearyHygroregulator
    ) {
        super(alvearyHygroregulator, 1, "CanInv");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (slotIndex != SLOT_INPUT || itemStack.isEmpty()) {
            return false;
        }

        return FluidUtil.getFluidContained(itemStack)
                .map(fluid -> tile.getTankManager().canFillFluidType(fluid))
                .orElse(false);
    }
}
