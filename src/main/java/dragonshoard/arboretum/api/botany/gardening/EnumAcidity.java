
package dragonshoard.arboretum.api.botany.gardening;

import net.minecraft.ChatFormatting;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.botany.IBotanyColored;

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
