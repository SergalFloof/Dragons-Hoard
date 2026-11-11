
package dragonshoard.forestry.core.utils;

import net.minecraft.ChatFormatting;

import dragonshoard.forestry.api.gui.style.ITextStyle;

public class GuiElementUtil {

    private GuiElementUtil() {
    }

    public static String getFormattedString(ITextStyle style, String rawText) {
        StringBuilder modifiers = new StringBuilder();

        if (style.isBold()) {
            modifiers.append(ChatFormatting.BOLD);
        }

        if (style.isItalic()) {
            modifiers.append(ChatFormatting.ITALIC);
        }

        if (style.isUnderlined()) {
            modifiers.append(ChatFormatting.UNDERLINE);
        }

        if (style.isStrikethrough()) {
            modifiers.append(ChatFormatting.STRIKETHROUGH);
        }

        if (style.isObfuscated()) {
            modifiers.append(ChatFormatting.OBFUSCATED);
        }

        modifiers.append(rawText);

        return modifiers.toString();
    }
}