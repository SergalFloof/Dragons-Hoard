
package dragonshoard.arboretum.genetics.machine.indexer;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class SpeciesList {

    private final List<Integer> drones;
    private final List<Integer> queens;
    private final List<Integer> princesses;
    private final List<ItemStack> bees;

    SpeciesList() {
        this.drones = new ArrayList<>();
        this.queens = new ArrayList<>();
        this.princesses = new ArrayList<>();
        this.bees = new ArrayList<>();
    }

    public void add(final ItemStack stack) {
        this.bees.add(stack);
    }

    public List<Integer> getDrones() {
        return this.drones;
    }

    public List<Integer> getQueens() {
        return this.queens;
    }

    public List<Integer> getPrincesses() {
        return this.princesses;
    }

    public List<ItemStack> getBees() {
        return this.bees;
    }
}
