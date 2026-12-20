
package dragonshoard.arboretum.core.utils;

import dragonshoard.arboretum.api.gui.style.ITextStyle;
import net.minecraft.ChatFormatting;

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