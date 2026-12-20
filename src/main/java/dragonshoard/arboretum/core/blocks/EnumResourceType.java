package dragonshoard.arboretum.core.blocks;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;

public enum EnumResourceType implements StringRepresentable {
    APATITE(0, true),
    COPPER(1, true),
    TIN(2, true),
    BRONZE(3, false);

    public static final EnumResourceType[] VALUES = values();

    private final int meta;
    private final boolean hasOre;

    EnumResourceType(int meta, boolean hasOre) {
        this.meta = meta;
        this.hasOre = hasOre;
    }

    public int getMeta() {
        return meta;
    }

    public boolean hasOre() {
        return hasOre;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String getName() {
        return getSerializedName();
    }
}
