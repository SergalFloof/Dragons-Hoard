
package dragonshoard.binnie.extratrees.blocks.decor;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class ItemHedge extends BlockItem {

    public ItemHedge(Properties properties) {
        super(BlockHedgeRegistration.HEDGE.get(), properties);
    }

    @Override
    public String getName(ItemStack stack) {
        // TODO: Replace with the proper hedge name.
        return "";
    }
}
