
package dragonshoard.arboretum.apiculture.inventory;

import javax.annotation.Nullable;

import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHygroregulator;
import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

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
