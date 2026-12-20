
package dragonshoard.arboretum.core.gui.slots;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * A slot that does not allow items to be inserted.
 */
public class SlotOutput extends SlotWatched {

    public SlotOutput(Container container, int slotIndex, int posX, int posY) {
        super(container, slotIndex, posX, posY);
    }

    @Override
    public boolean mayPlace(ItemStack itemStack) {
        return false;
    }
}
