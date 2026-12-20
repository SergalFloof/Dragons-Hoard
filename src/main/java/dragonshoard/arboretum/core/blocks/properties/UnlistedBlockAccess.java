
package dragonshoard.arboretum.core.blocks.properties;

import net.minecraft.world.level.BlockAndTintGetter;

public final class UnlistedBlockAccess {
    public static final String PROPERTY_NAME = "blockaccess";

    private UnlistedBlockAccess() {
    }

    public static boolean isValid(BlockAndTintGetter value) {
        return value != null;
    }

    public static String valueToString(BlockAndTintGetter value) {
        return String.valueOf(value);
    }
}
