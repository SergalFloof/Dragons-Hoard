
package dragonshoard.arboretum.core.gui.slots;

import dragonshoard.arboretum.core.gui.IContainerCrafting;
import net.minecraft.world.Container;

public class SlotCraftMatrix extends SlotForestry {

    private final IContainerCrafting eventHandler;
    private final int slot;

    public SlotCraftMatrix(
            IContainerCrafting container,
            Container inventory,
            int slot,
            int x,
            int y
    ) {
        super(inventory, slot, x, y);
        this.eventHandler = container;
        this.slot = slot;

        setPhantom();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        eventHandler.onCraftMatrixChanged(this.container, slot);
    }
}
