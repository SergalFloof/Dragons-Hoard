
package dragonshoard.binnie.extratrees.blocks.wood;

import dragonshoard.forestry.core.items.IColoredItem;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

public class ItemBlockETWoodDoor
        extends ItemBlockETWood<BlockETDoor>
        implements IColoredItem {

    public ItemBlockETWoodDoor(BlockETDoor block) {
        super(block);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return super.useOn(context);
    }

    @Override
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        return getBlock().getWoodType(0).getPlank().getColour();
    }
}
