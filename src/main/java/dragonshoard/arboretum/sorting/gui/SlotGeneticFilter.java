package dragonshoard.arboretum.sorting.gui;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

public class SlotGeneticFilter extends Slot {

    private boolean enabled = true;

    public SlotGeneticFilter(
            Container inventory,
            int index,
            int xPosition,
            int yPosition
    ) {
        super(inventory, index, xPosition, yPosition);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean isActive() {
        return enabled;
    }
}