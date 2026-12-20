
package dragonshoard.arboretum.apiculture.items;

import dragonshoard.arboretum.core.items.ItemOverlay;
import net.minecraft.world.item.ItemStack;

public class ItemPropolis extends ItemOverlay {

    public ItemPropolis() {
        super(EnumPropolis.VALUES);
    }

    public ItemStack get(EnumPropolis propolis, int amount) {
        return createOverlayStack(propolis.ordinal(), amount);
    }
}
