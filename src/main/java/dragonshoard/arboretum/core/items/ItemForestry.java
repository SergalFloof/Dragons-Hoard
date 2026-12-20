package dragonshoard.arboretum.core.items;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.utils.ItemTooltipUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Base class for Forestry items.
 *
 * Creative tab membership is handled by the modern creative-tab registration
 * system rather than by setting a tab directly on the item.
 */
public class ItemForestry extends Item {

    public ItemForestry() {
        this(new Item.Properties());
    }

    public ItemForestry(Item.Properties properties) {
        super(properties);
    }

    public ItemStack getItemStack() {
        return new ItemStack(this);
    }

    public ItemStack getItemStack(int amount) {
        return new ItemStack(this, amount);
    }

    /**
     * Adds Forestry's localized tooltip text.
     */
    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag) {

        super.appendHoverText(stack, level, tooltip, flag);
        ItemTooltipUtil.addInformation(stack, level, tooltip, flag);
    }
}