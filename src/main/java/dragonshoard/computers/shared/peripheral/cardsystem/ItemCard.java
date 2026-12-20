package dragonshoard.computers.shared.peripheral.cardsystem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class ItemCard extends Item
{
    public ItemCard()
    {
        super(new Item.Properties().stacksTo(1));
    }

    /**
     * Sets the card's colour.
     *
     * Values are 0-15, matching the old wool colour metadata.
     * CustomModelData is used by the item JSON models.
     */
    public static void setColor(ItemStack stack, int color)
    {
        int safeColor = Math.max(0, Math.min(15, color));

        stack.getOrCreateTag().putInt("CustomModelData", safeColor);
    }

    /**
     * Gets the card's colour.
     */
    public static int getColor(ItemStack stack)
    {
        if (!stack.hasTag())
        {
            return 0;
        }

        return Math.max(
            0,
            Math.min(15, stack.getTag().getInt("CustomModelData"))
        );
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltip,
        TooltipFlag flag
    )
    {
        super.appendHoverText(stack, level, tooltip, flag);

        if (stack.hasTag() && stack.getTag().contains("data"))
        {
            String line1 = stack.getTag().getString("line1");

            if (!line1.isEmpty())
            {
                tooltip.add(
                    Component.literal(line1).withStyle(ChatFormatting.GRAY)
                );
            }
        }
    }
}