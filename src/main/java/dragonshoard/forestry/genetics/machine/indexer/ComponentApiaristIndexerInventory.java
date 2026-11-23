
package dragonshoard.forestry.genetics.machine.indexer;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.SetList;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ComponentApiaristIndexerInventory
        extends ComponentIndexerInventory<ComponentApiaristIndexerInventory.Mode> {

    public ComponentApiaristIndexerInventory(final Machine machine) {
        super(machine);
    }

    @Override
    public void Sort() {
        // Remove invalid entries before sorting.
        int i = 0;
        while (i < this.getIndexerInventory().size()) {
            ItemStack stack = this.getIndexerInventory().get(i);

            if (stack == null || stack.isEmpty()) {
                this.getIndexerInventory().remove(i);
            } else {
                ++i;
            }
        }

        if (!this.isNeedsSorting() || this.getSortingMode() == null) {
            return;
        }

        this.setNeedsSorting(false);
        this.guiRefreshCounter = this.getGuiRefreshCounter() + 1;

        switch (this.getSortingMode()) {
            case Species:
            case Type: {
                Map<Integer, SpeciesIndices> speciesList = new HashMap<>();

                for (int index = 0; index < this.getIndexerInventory().size(); index++) {
                    ItemStack stack = this.getIndexerInventory().get(index);
                    int species = stack.getDamageValue();

                    SpeciesIndices indices = speciesList.computeIfAbsent(
                            species,
                            key -> new SpeciesIndices()
                    );

                    if (BeeManager.beeRoot.isDrone(stack)) {
                        indices.drones.add(index);
                    } else if (BeeManager.beeRoot.isMated(stack)) {
                        indices.queens.add(index);
                    } else {
                        indices.princesses.add(index);
                    }
                }

                this.sortedInventory = new SetList<>();

                switch (this.getSortingMode()) {
                    case Species: {
                        for (int species = 0; species < 1024; species++) {
                            SpeciesIndices indices = speciesList.get(species);

                            if (indices != null) {
                                this.getSortedInventory().addAll(indices.queens);
                                this.getSortedInventory().addAll(indices.princesses);
                                this.getSortedInventory().addAll(indices.drones);
                            }
                        }
                        break;
                    }

                    case Type: {
                        for (int species = 0; species < 1024; species++) {
                            SpeciesIndices indices = speciesList.get(species);

                            if (indices != null) {
                                this.getSortedInventory().addAll(indices.queens);
                            }
                        }

                        for (int species = 0; species < 1024; species++) {
                            SpeciesIndices indices = speciesList.get(species);

                            if (indices != null) {
                                this.getSortedInventory().addAll(indices.princesses);
                            }
                        }

                        for (int species = 0; species < 1024; species++) {
                            SpeciesIndices indices = speciesList.get(species);

                            if (indices != null) {
                                this.getSortedInventory().addAll(indices.drones);
                            }
                        }
                        break;
                    }

                    default:
                        break;
                }
                break;
            }

            default: {
                this.getSortedInventory().clear();

                for (i = 0; i < this.getIndexerInventory().size(); i++) {
                    this.getSortedInventory().add(i);
                }
                break;
            }
        }
    }

    @Override
    public boolean isEmpty() {
        return this.getSortedInventory().isEmpty();
    }

    /**
     * This inventory does not support removal through the no-update
     * container operation.
     */
    @Override
    public ItemStack removeItemNoUpdate(final int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public void clearContent() {
        // The indexer inventory is managed by its indexing component.
    }

    @Override
    public boolean stillValid(final Player player) {
        return true;
    }

    @Override
    public boolean canPlaceItem(final int index, final ItemStack stack) {
        return true;
    }

    public enum Mode {
        None,
        Species,
        Type
    }

    private static class SpeciesIndices {
        private final List<Integer> drones = new ArrayList<>();
        private final List<Integer> queens = new ArrayList<>();
        private final List<Integer> princesses = new ArrayList<>();
    }
}
