
package dragonshoard.arboretum.core.inventory;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.core.tiles.EscritoireGame;
import dragonshoard.arboretum.core.tiles.TileEscritoire;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.arboretum.core.utils.SlotUtil;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class InventoryEscritoire extends InventoryAdapterTile<TileEscritoire> {

    public static final short SLOT_ANALYZE = 0;
    public static final short SLOT_RESULTS_1 = 1;
    public static final short SLOTS_RESULTS_COUNT = 6;
    public static final short SLOT_INPUT_1 = 7;
    public static final short SLOTS_INPUT_COUNT = 5;

    public InventoryEscritoire(TileEscritoire escritoire) {
        super(escritoire, 12, "Items");
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (slotIndex >= SLOT_INPUT_1
                && slotIndex < SLOT_INPUT_1
                + tile.getGame().getSampleSize(SLOTS_INPUT_COUNT)) {

            ItemStack specimen = getStackInSlot(SLOT_ANALYZE);

            if (specimen.isEmpty()) {
                return false;
            }

            IIndividual individual =
                    AlleleManager.alleleRegistry.getIndividual(specimen);

            return individual != null
                    && individual.getGenome().getPrimary()
                    .getResearchSuitability(itemStack) > 0;
        }

        return slotIndex == SLOT_ANALYZE
                && (AlleleManager.alleleRegistry.isIndividual(itemStack)
                || GeneticsUtil.getGeneticEquivalent(itemStack) != null);
    }

    @Override
    public boolean isLocked(int slotIndex) {
        if (slotIndex == SLOT_ANALYZE) {
            return false;
        }

        if (getStackInSlot(SLOT_ANALYZE).isEmpty()) {
            return true;
        }

        if (SlotUtil.isSlotInRange(
                slotIndex, SLOT_INPUT_1, SLOTS_INPUT_COUNT)) {
            return slotIndex >= SLOT_INPUT_1
                    + tile.getGame().getSampleSize(SLOTS_INPUT_COUNT);
        }

        return false;
    }

    @Override
    public boolean canExtractItem(
            int slotIndex, ItemStack itemStack, Direction side) {
        return SlotUtil.isSlotInRange(
                slotIndex, SLOT_RESULTS_1, SLOTS_RESULTS_COUNT);
    }

    @Override
    public void setInventorySlotContents(int slotIndex, ItemStack itemStack) {
        super.setInventorySlotContents(slotIndex, itemStack);

        if (slotIndex == SLOT_ANALYZE) {
            ItemStack specimen = getStackInSlot(SLOT_ANALYZE);

            if (!specimen.isEmpty()
                    && !AlleleManager.alleleRegistry.isIndividual(specimen)) {

                ItemStack equivalent =
                        GeneticsUtil.convertToGeneticEquivalent(specimen);

                if (AlleleManager.alleleRegistry.isIndividual(equivalent)) {
                    super.setInventorySlotContents(SLOT_ANALYZE, equivalent);
                }
            }

            Level level = tile.getLevel();

            if (level != null && !level.isClientSide) {
                EscritoireGame game = tile.getGame();
                game.initialize(getStackInSlot(SLOT_ANALYZE));
            }
        }
    }
}
