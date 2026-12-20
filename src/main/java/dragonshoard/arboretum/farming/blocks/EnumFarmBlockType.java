
package dragonshoard.arboretum.farming.blocks;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;

public enum EnumFarmBlockType implements StringRepresentable {
    PLAIN,
    BAND,
    GEARBOX,
    HATCH,
    VALVE,
    CONTROL;

    public static final EnumFarmBlockType[] VALUES = values();

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
