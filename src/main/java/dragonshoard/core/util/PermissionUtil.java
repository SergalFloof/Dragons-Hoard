
package dragonshoard.core.util;

import dragonshoard.api.core.IPlayerOwned;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class PermissionUtil {

    public static final Object PERM_VIEW = "buildcraft.view";
    public static final Object PERM_EDIT = "buildcraft.edit";
    public static final Object PERM_DESTROY = "buildcraft.destroy";

    private static final int MAX_INTERACT_DISTANCE_SQ = 64;

    public static boolean hasPermission(Object type, PermissionBlock attempting, PermissionBlock target) {
        return true;
    }

    public static boolean hasPermission(Object type, GameProfile attempting, PermissionBlock target) {
        return true;
    }

    public static boolean hasPermission(Object type, Player attempting, PermissionBlock target) {
        if (attempting.distanceToSqr(
                target.pos.getX() + 0.5D,
                target.pos.getY() + 0.5D,
                target.pos.getZ() + 0.5D
        ) > MAX_INTERACT_DISTANCE_SQ) {
            return false;
        }

        return true;
    }

    public static PermissionBlock createFrom(Level level, BlockPos pos) {
        BlockEntity tile = level.getBlockEntity(pos);
        IPlayerOwned owned = null;

        if (tile instanceof IPlayerOwned playerOwned) {
            owned = playerOwned;
        }

        return new PermissionBlock(owned, pos);
    }

    public static class PermissionBlock {
        public final IPlayerOwned owned;
        public final BlockPos pos;

        public PermissionBlock(IPlayerOwned owned, BlockPos pos) {
            this.owned = owned;
            this.pos = pos;
        }
    }
}
