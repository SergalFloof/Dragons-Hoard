package dragonshoard.arboretum.energy.inventory;

import dragonshoard.arboretum.api.fuels.FuelManager;
import dragonshoard.arboretum.core.inventory.InventoryAdapterTile;
import dragonshoard.arboretum.core.utils.SlotUtil;
import dragonshoard.arboretum.energy.tiles.TileEnginePeat;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

public class InventoryEnginePeat extends InventoryAdapterTile<TileEnginePeat> {

    public static final short SLOT_FUEL = 0;
    public static final short SLOT_WASTE_1 = 1;
    public static final short SLOT_WASTE_COUNT = 4;

    public InventoryEnginePeat(TileEnginePeat engineCopper) {
        super(engineCopper, 5, "Items");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        return slotIndex == SLOT_FUEL
                && FuelManager.copperEngineFuel.containsKey(itemStack);
    }

    @Override
    public boolean canExtractItem(int slotIndex, ItemStack itemStack, Direction side) {
        return SlotUtil.isSlotInRange(
                slotIndex,
                SLOT_WASTE_1,
                SLOT_WASTE_COUNT
        );
    }
}