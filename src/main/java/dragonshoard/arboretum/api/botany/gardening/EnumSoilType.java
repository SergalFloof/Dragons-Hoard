
package dragonshoard.arboretum.api.botany.gardening;

import dragonshoard.arboretum.api.botany.IBotanyColored;
import net.minecraft.ChatFormatting;

public enum EnumSoilType implements IBotanyColored {
    SOIL(ChatFormatting.DARK_GRAY),
    LOAM(ChatFormatting.GOLD),
    FLOWERBED(ChatFormatting.LIGHT_PURPLE);

    private final ChatFormatting color;

    EnumSoilType(ChatFormatting color) {
        this.color = color;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase();
    }

    @Override
    public ChatFormatting getColor() {
        return color;
    }
}
