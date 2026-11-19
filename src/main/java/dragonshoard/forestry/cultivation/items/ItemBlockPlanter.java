
package dragonshoard.forestry.cultivation.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.items.ItemBlockForestry;
import dragonshoard.forestry.cultivation.blocks.BlockPlanter;

public class ItemBlockPlanter extends ItemBlockForestry<BlockPlanter> {

    public ItemBlockPlanter(BlockPlanter block) {
        super(block);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                "block.dragonshoard.forestry.planter." + (BlockPlanter.isManual(stack) ? "manual" : "managed"),
                super.getName(stack)
        );
    }
}
