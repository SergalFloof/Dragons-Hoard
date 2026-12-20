package dragonshoard.arboretum.climatology.blocks;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public enum State implements StringRepresentable {
    ON,
    OFF;

    public static final EnumProperty<State> PROPERTY =
            EnumProperty.create("state", State.class);

    public static State fromBool(boolean value) {
        return value ? ON : OFF;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ENGLISH);
    }
}