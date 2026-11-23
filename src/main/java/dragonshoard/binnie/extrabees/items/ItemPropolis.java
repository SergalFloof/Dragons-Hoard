
package dragonshoard.binnie.extrabees.items;

import dragonshoard.binnie.extrabees.items.types.EnumPropolis;
import dragonshoard.forestry.core.items.IColoredItem;

import net.minecraft.world.item.ItemStack;

public class ItemPropolis extends ItemProduct<EnumPropolis>
        implements IColoredItem {

    public ItemPropolis() {
        super(EnumPropolis.values());
    }

    @Override
    public int getColorFromItemstack(
            ItemStack itemStack,
            int tintIndex
    ) {
        EnumPropolis type = get(itemStack);
        return type.getSpriteColour(tintIndex);
    }
}
