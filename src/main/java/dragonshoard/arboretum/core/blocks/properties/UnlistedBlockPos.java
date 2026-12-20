
package dragonshoard.arboretum.core.blocks.properties;

import net.minecraft.core.BlockPos;

public final class UnlistedBlockPos {
    public static final String PROPERTY_NAME = "pos";

    private UnlistedBlockPos() {
    }

    public static boolean isValid(BlockPos value) {
        return value != null;
    }

    public static String valueToString(BlockPos value) {
        return String.valueOf(value);
    }
}
