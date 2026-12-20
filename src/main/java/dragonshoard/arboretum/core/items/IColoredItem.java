
package dragonshoard.arboretum.core.items;

import net.minecraft.world.item.ItemStack;

public interface IColoredItem {
    int getColorFromItemstack(ItemStack stack, int tintIndex);
}
