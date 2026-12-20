
package dragonshoard.arboretum.core.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ItemTooltipUtil {

    public static void addInformation(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag) {
        String tooltipKey = stack.getDescriptionId() + ".tooltip";

        if (Translator.canTranslateToLocal(tooltipKey)) {
            tooltip.add(Component.translatable(tooltipKey));
        }
    }

    public static void addShiftInformation(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag) {
        tooltip.add(Component.literal(
                "<" + Translator.translateToLocal("for.gui.tooltip.tmi") + ">"
        ).withStyle(ChatFormatting.ITALIC));
    }

    public static List<Component> getInformation(ItemStack stack) {
        Minecraft minecraft = Minecraft.getInstance();
        TooltipFlag flag = minecraft.options.advancedItemTooltips
                ? TooltipFlag.ADVANCED
                : TooltipFlag.NORMAL;

        return getInformation(stack, minecraft.player, flag);
    }

    public static List<Component> getInformation(
            ItemStack stack,
            @Nullable Player player,
            TooltipFlag flag) {
        if (stack.isEmpty()) {
            return Collections.emptyList();
        }

        List<Component> tooltip = new ArrayList<>(
                stack.getTooltipLines(player, flag)
        );

        for (int i = 0; i < tooltip.size(); i++) {
            Component line = tooltip.get(i);

            if (i == 0) {
                tooltip.set(i, line.copy()
                        .withStyle(stack.getRarity().getStyleModifier()));
            } else {
                tooltip.set(i, line.copy()
                        .withStyle(ChatFormatting.GRAY));
            }
        }

        return tooltip;
    }
}
