
package dragonshoard.api.enums;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;

public enum EnumPowerStage implements StringRepresentable {

    BLUE,
    GREEN,
    YELLOW,
    RED,
    OVERHEAT,
    BLACK;

    public static final EnumPowerStage[] VALUES = values();

    private final String modelName;

    EnumPowerStage() {
        this.modelName = name().toLowerCase(Locale.ROOT);
    }

    public String getModelName() {
        return this.modelName;
    }

    @Override
    public String getSerializedName() {
        return getModelName();
    }
}
