
package dragonshoard.misc.pipes.core;

import dragonshoard.api.pipes.core.ICustomPipeConnection;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;



public enum DefaultPipeConnection implements ICustomPipeConnection {
    INSTANCE;

    @Override
    public float getExtension(
            BlockAndTintGetter level,
            BlockPos pos,
            Direction face,
            net.minecraft.world.level.block.state.BlockState state
    ) {
        VoxelShape shape = state.getCollisionShape(level, pos, CollisionContext.empty());

        if (shape.isEmpty()) {
            return 0;
        }

        AABB bb = shape.bounds();

        return switch (face) {
            case DOWN -> (float) bb.minY;
            case UP -> 1 - (float) bb.maxY;
            case NORTH -> (float) bb.minZ;
            case SOUTH -> 1 - (float) bb.maxZ;
            case WEST -> (float) bb.minX;
            case EAST -> 1 - (float) bb.maxX;
        };
    }
}
