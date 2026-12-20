
package dragonshoard.arboretum.api.botany.gardening;

import net.minecraft.ChatFormatting;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.botany.IBotanyColored;

public enum EnumMoisture implements IBotanyColored {
    DRY(ChatFormatting.YELLOW),
    NORMAL(null),
    DAMP(ChatFormatting.DARK_BLUE);

    @Nullable
    private final ChatFormatting color;

    EnumMoisture(@Nullable ChatFormatting color) {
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

    public static EnumMoisture getFromValue(float rawMoisture) {
        if (rawMoisture <= -1.0f) {
            return DRY;
        } else if (rawMoisture >= 1.0f) {
            return DAMP;
        } else {
            return NORMAL;
        }
    }
}
