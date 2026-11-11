package dragonshoard.forestry.core.items;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class ItemBlockNBT extends ItemBlockForestry<Block> {

    public ItemBlockNBT(Block block) {
        super(block);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        if (stack.hasTag()) {
            tooltip.add(Component.literal(
                    "There are still some scribbles on this."
            ));
        }
    }
}