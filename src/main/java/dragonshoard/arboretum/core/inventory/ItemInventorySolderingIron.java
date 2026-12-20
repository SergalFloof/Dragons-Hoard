
package dragonshoard.arboretum.core.inventory;

import com.google.common.collect.ImmutableSet;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.ICircuit;
import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import dragonshoard.arboretum.api.core.IErrorSource;
import dragonshoard.arboretum.api.core.IErrorState;
import dragonshoard.arboretum.core.circuits.CircuitRecipe;
import dragonshoard.arboretum.core.circuits.CircuitRegistry;
import dragonshoard.arboretum.core.circuits.EnumCircuitBoardType;
import dragonshoard.arboretum.core.circuits.ItemCircuitBoard;
import dragonshoard.arboretum.core.circuits.SolderManager;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.core.util.datastructures.RevolvingList;

public class ItemInventorySolderingIron extends ItemInventory implements IErrorSource {

    private final RevolvingList<ICircuitLayout> layouts =
            new RevolvingList<>(
                    ChipsetManager.circuitRegistry
                            .getRegisteredLayouts().values()
            );

    private static final int INPUT_CIRCUIT_BOARD_SLOT = 0;
    private static final int FINISHED_CIRCUIT_BOARD_SLOT = 1;
    private static final int INGREDIENT_SLOT_START = 2;
    private static final int INGREDIENT_SLOT_COUNT = 4;

    public ItemInventorySolderingIron(Player player, ItemStack itemStack) {
        super(player, 6, itemStack);

        layouts.setCurrent(
                ChipsetManager.circuitRegistry.getDefaultLayout()
        );
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    public ICircuitLayout getLayout() {
        return layouts.getCurrent();
    }

    public void setLayout(ICircuitLayout layout) {
        layouts.setCurrent(layout);
    }

    public void advanceLayout() {
        layouts.rotateRight();
    }

    public void regressLayout() {
        layouts.rotateLeft();
    }

    private ICircuit[] getCircuits(boolean doConsume) {
        ICircuit[] circuits = new ICircuit[INGREDIENT_SLOT_COUNT];

        for (int i = 0; i < INGREDIENT_SLOT_COUNT; i++) {
            int slot = INGREDIENT_SLOT_START + i;
            ItemStack ingredient = getItem(slot);

            if (!ingredient.isEmpty()) {
                CircuitRecipe recipe =
                        SolderManager.getMatchingRecipe(
                                layouts.getCurrent(),
                                ingredient
                        );

                if (recipe != null) {
                    if (doConsume) {
                        removeItem(
                                slot,
                                recipe.getResource().getCount()
                        );
                    }

                    circuits[i] = recipe.getCircuit();
                }
            }
        }

        return circuits;
    }

    @Override
    public void onSlotClick(int slotIndex, Player player) {
        if (layouts.getCurrent() == CircuitRegistry.DUMMY_LAYOUT) {
            return;
        }

        ItemStack inputCircuitBoard =
                getItem(INPUT_CIRCUIT_BOARD_SLOT);

        if (inputCircuitBoard.isEmpty()
                || inputCircuitBoard.getCount() > 1) {
            return;
        }

        if (!getItem(FINISHED_CIRCUIT_BOARD_SLOT).isEmpty()) {
            return;
        }

        // Need a chipset item.
        if (!ChipsetManager.circuitRegistry.isChipset(inputCircuitBoard)) {
            return;
        }

        // Read the board type from its NBT data.
        EnumCircuitBoardType type =
                ItemCircuitBoard.getBoardType(inputCircuitBoard);

        if (getCircuitCount() != type.getSockets()) {
            return;
        }

        ICircuit[] circuits = getCircuits(true);

        ItemStack outputCircuitBoard =
                ItemCircuitBoard.createCircuitboard(
                        type,
                        layouts.getCurrent(),
                        circuits
                );

        setItem(FINISHED_CIRCUIT_BOARD_SLOT, outputCircuitBoard);
        setItem(INPUT_CIRCUIT_BOARD_SLOT, ItemStack.EMPTY);
    }

    private int getCircuitCount() {
        ICircuit[] circuits = getCircuits(false);
        int count = 0;

        for (ICircuit circuit : circuits) {
            if (circuit != null) {
                count++;
            }
        }

        return count;
    }

    @Override
    public ImmutableSet<IErrorState> getErrorStates() {
        ImmutableSet.Builder<IErrorState> errorStates =
                ImmutableSet.builder();

        if (layouts.getCurrent() == CircuitRegistry.DUMMY_LAYOUT) {
            errorStates.add(EnumErrorCode.NO_CIRCUIT_LAYOUT);
        }

        ItemStack blankCircuitBoard =
                getItem(INPUT_CIRCUIT_BOARD_SLOT);

        if (blankCircuitBoard.isEmpty()) {
            errorStates.add(EnumErrorCode.NO_CIRCUIT_BOARD);
        } else {
            // Board types are stored in NBT, not in item damage.
            EnumCircuitBoardType type =
                    ItemCircuitBoard.getBoardType(blankCircuitBoard);

            int circuitCount = 0;

            for (int i = 0; i < type.getSockets(); i++) {
                if (!getItem(INGREDIENT_SLOT_START + i).isEmpty()) {
                    circuitCount++;
                }
            }

            if (circuitCount != type.getSockets()) {
                errorStates.add(EnumErrorCode.CIRCUIT_MISMATCH);
            } else {
                int count = getCircuitCount();

                if (count != type.getSockets()) {
                    errorStates.add(EnumErrorCode.NO_CIRCUIT_LAYOUT);
                }
            }
        }

        return errorStates.build();
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        }

        Item item = itemStack.getItem();

        if (slotIndex == INPUT_CIRCUIT_BOARD_SLOT) {
            return item instanceof ItemCircuitBoard;
        }

        if (slotIndex >= INGREDIENT_SLOT_START
                && slotIndex < INGREDIENT_SLOT_START + INGREDIENT_SLOT_COUNT) {

            CircuitRecipe recipe =
                    SolderManager.getMatchingRecipe(
                            layouts.getCurrent(),
                            itemStack
                    );

            return recipe != null;
        }

        return false;
    }
}
