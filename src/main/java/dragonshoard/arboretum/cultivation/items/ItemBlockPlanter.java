
package dragonshoard.arboretum.cultivation.items;

import dragonshoard.arboretum.core.items.ItemBlockForestry;
import dragonshoard.arboretum.cultivation.blocks.BlockPlanter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class ItemBlockPlanter extends ItemBlockForestry<BlockPlanter> {

    public ItemBlockPlanter(BlockPlanter block) {
        super(block);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                "block.dragonshoard.arboretum.planter." + (BlockPlanter.isManual(stack) ? "manual" : "managed"),
                super.getName(stack)
        );
    }
}
