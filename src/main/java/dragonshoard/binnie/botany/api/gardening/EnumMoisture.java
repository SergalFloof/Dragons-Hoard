
package dragonshoard.binnie.botany.api.gardening;

import dragonshoard.binnie.botany.api.IBotanyColored;

import net.minecraft.ChatFormatting;

import javax.annotation.Nullable;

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
