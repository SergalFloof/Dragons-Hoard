package dragonshoard.arboretum.core.gui.minecraft;

import dragonshoard.arboretum.core.gui.Tooltip;
import net.minecraft.ChatFormatting;

public class MinecraftTooltip extends Tooltip {

    public static int getOutline(final ITooltipType type) {
        return TypeColour.valueOf(type.toString()).getOutline();
    }

    public static String getTitle(final ITooltipType type) {
        return TypeColour.valueOf(type.toString()).getTitle();
    }

    public static String getBody(final ITooltipType type) {
        return TypeColour.valueOf(type.toString()).getBody();
    }

    public enum Type implements ITooltipType {
        ERROR,
        WARNING
    }

    private enum TypeColour {
        STANDARD(5243135, ChatFormatting.WHITE, ChatFormatting.GRAY),
        HELP(5046016, ChatFormatting.GREEN, ChatFormatting.DARK_GREEN),
        INFORMATION(49151, ChatFormatting.AQUA, ChatFormatting.DARK_AQUA),
        ERROR(16724224, ChatFormatting.RED, ChatFormatting.DARK_RED),
        WARNING(16752384, ChatFormatting.YELLOW, ChatFormatting.GOLD),
        USER(9839667, ChatFormatting.RED, ChatFormatting.DARK_RED),
        POWER(9006592, ChatFormatting.YELLOW, ChatFormatting.GOLD);

        private final int outline;
        private final String mainText;
        private final String bodyText;

        TypeColour(
                final int outline,
                final ChatFormatting mainText,
                final ChatFormatting bodyText
        ) {
            this.outline = outline;
            this.mainText = mainText.toString();
            this.bodyText = bodyText.toString();
        }

        public int getOutline() {
            return this.outline;
        }

        public String getTitle() {
            return this.mainText;
        }

        public String getBody() {
            return this.bodyText;
        }
    }
}