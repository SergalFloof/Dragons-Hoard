package dragonshoard.arboretum.core.inventory;

import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.core.tiles.TileAnalyzer;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.arboretum.core.utils.SlotUtil;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

public class InventoryAnalyzer extends InventoryAdapterTile<TileAnalyzer> {
    public static final short SLOT_ANALYZE = 0;
    public static final short SLOT_CAN = 1;
    public static final short SLOT_INPUT_1 = 2;
    public static final short SLOT_INPUT_COUNT = 6;
    public static final short SLOT_OUTPUT_1 = 8;
    public static final short SLOT_OUTPUT_COUNT = 4;

    public InventoryAnalyzer(TileAnalyzer analyzer) {
        super(analyzer, 12, "Items");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (SlotUtil.isSlotInRange(slotIndex, SLOT_INPUT_1, SLOT_INPUT_COUNT)) {
            return AlleleManager.alleleRegistry.isIndividual(itemStack)
                    || GeneticsUtil.getGeneticEquivalent(itemStack) != null;
        } else if (slotIndex == SLOT_CAN) {
            FluidStack fluid = FluidUtil.getFluidContained(itemStack).orElse(FluidStack.EMPTY);
            return !fluid.isEmpty() && tile.getTankManager().canFillFluidType(fluid);
        }

        return false;
    }

    @Override
    public boolean canExtractItem(int slotIndex, ItemStack stack, Direction side) {
        return SlotUtil.isSlotInRange(slotIndex, SLOT_OUTPUT_1, SLOT_OUTPUT_COUNT);
    }

    @Override
    public void setInventorySlotContents(int slotId, ItemStack itemStack) {
        if (ModuleHelper.isEnabled(ForestryModuleUids.ARBORICULTURE)
                && !itemStack.isEmpty()
                && !TreeManager.treeRoot.isMember(itemStack)) {
            itemStack = GeneticsUtil.convertToGeneticEquivalent(itemStack);
        }

        super.setInventorySlotContents(slotId, itemStack);
    }
}