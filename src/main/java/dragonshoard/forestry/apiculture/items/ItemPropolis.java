
package dragonshoard.forestry.apiculture.items;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.items.ItemOverlay;

public class ItemPropolis extends ItemOverlay {

    public ItemPropolis() {
        super(EnumPropolis.VALUES);
    }

    public ItemStack get(EnumPropolis propolis, int amount) {
        return createOverlayStack(propolis.ordinal(), amount);
    }
}
