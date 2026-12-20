
package dragonshoard.arboretum.apiculture.items;

import dragonshoard.arboretum.apiculture.blocks.BlockCandle;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.arboretum.core.items.ItemBlockForestry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemBlockCandle extends ItemBlockForestry<BlockCandle>
        implements IColoredItem {

    public ItemBlockCandle(BlockCandle block) {
        super(block);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        if (tintIndex == 1) {
            CompoundTag tag = stack.getTag();

            if (tag != null && tag.contains(BlockCandle.colourTagName)) {
                return tag.getInt(BlockCandle.colourTagName);
            }
        }

        return 0xFFFFFF;
    }

    @Override
    public Component getName(ItemStack stack) {
        String translationKey = getBlock().getDescriptionId();

        CompoundTag tag = stack.getTag();

        if (tag != null && tag.contains(BlockCandle.colourTagName)) {
            translationKey += ".dyed";
        }

        if (BlockCandle.isLit(stack)) {
            translationKey += ".lit";
        } else {
            translationKey += ".stump";
        }

        return Component.translatable(translationKey);
    }
}
