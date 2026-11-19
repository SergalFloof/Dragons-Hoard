
package dragonshoard.binnie.botany.api.gardening;

import dragonshoard.binnie.botany.api.IBotanyColored;

import net.minecraft.ChatFormatting;

import javax.annotation.Nullable;

public enum EnumAcidity implements IBotanyColored {
    ACID(ChatFormatting.RED),
    NEUTRAL(null),
    ALKALINE(ChatFormatting.AQUA);

    @Nullable
    private final ChatFormatting color;

    EnumAcidity(@Nullable ChatFormatting color) {
        this.color = color;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase();
    }

    @Override
    @Nullable
    public ChatFormatting getColor() {
        return color;
    }

    public static EnumAcidity getFromValue(float rawAcidity) {
        if (rawAcidity <= -1.0f) {
            return ACID;
        } else if (rawAcidity >= 1.0f) {
            return ALKALINE;
        } else {
            return NEUTRAL;
        }
    }
}
