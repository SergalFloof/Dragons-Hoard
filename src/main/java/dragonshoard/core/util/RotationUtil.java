package dragonshoard.core.util;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RotationUtil {

    private RotationUtil() {
    }

    public static AABB rotateAABB(AABB aabb, Direction facing) {
        return switch (facing) {
            case DOWN -> new AABB(
                    aabb.minX, aabb.maxY, aabb.minZ,
                    aabb.maxX, aabb.minY, aabb.maxZ
            );

            case UP -> new AABB(
                    aabb.minX, 1.0 - aabb.maxY, aabb.minZ,
                    aabb.maxX, 1.0 - aabb.minY, aabb.maxZ
            );

            case NORTH -> new AABB(
                    aabb.minX, aabb.minZ, aabb.minY,
                    aabb.maxX, aabb.maxZ, aabb.maxY
            );

            case SOUTH -> new AABB(
                    aabb.minX, aabb.minZ, 1.0 - aabb.maxY,
                    aabb.maxX, aabb.maxZ, 1.0 - aabb.minY
            );

            case WEST -> new AABB(
                    aabb.minZ, aabb.minY, aabb.minX,
                    aabb.maxZ, aabb.maxY, aabb.maxX
            );

            case EAST -> new AABB(
                    1.0 - aabb.maxZ, aabb.minY, aabb.minX,
                    1.0 - aabb.minZ, aabb.maxY, aabb.maxX
            );
        };
    }

    public static Vec3 rotateVec3d(Vec3 vec, Rotation rotation) {
        return switch (rotation) {
            case NONE -> vec;
            case CLOCKWISE_90 -> new Vec3(
                    1.0 - vec.z, vec.y, vec.x
            );
            case CLOCKWISE_180 -> new Vec3(
                    1.0 - vec.x, vec.y, 1.0 - vec.z
            );
            case COUNTERCLOCKWISE_90 -> new Vec3(
                    vec.z, vec.y, 1.0 - vec.x
            );
        };
    }

    public static Direction rotateAll(Direction facing) {
        return switch (facing) {
            case NORTH -> Direction.EAST;
            case EAST -> Direction.SOUTH;
            case SOUTH -> Direction.WEST;
            case WEST -> Direction.UP;
            case UP -> Direction.DOWN;
            case DOWN -> Direction.NORTH;
        };
    }

    public static Rotation invert(Rotation rotation) {
        return switch (rotation) {
            case NONE -> Rotation.NONE;
            case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
            case CLOCKWISE_180 -> Rotation.CLOCKWISE_180;
            case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
        };
    }
}