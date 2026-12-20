package dragonshoard.computers.shared.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nonnull;
import java.util.List;

public class WorldUtil
{
    public static boolean isBlockInWorld(Level world, BlockPos pos)
    {
        return pos.getY() >= world.getMinBuildHeight()
            && pos.getY() < world.getMaxBuildHeight();
    }

    public static boolean isLiquidBlock(Level world, BlockPos pos)
    {
        return isBlockInWorld(world, pos)
            && !world.getFluidState(pos).isEmpty();
    }

    public static BlockPos moveCoords(BlockPos pos, Direction dir)
    {
        return pos.relative(dir);
    }

    public static Pair<Entity, Vec3> rayTraceEntities(
        Level world,
        Vec3 vecStart,
        Vec3 vecDir,
        double distance
    )
    {
        Vec3 vecEnd = vecStart.add(vecDir.scale(distance));

        // Raycast for blocks
        BlockHitResult result = world.clip(
            new ClipContext(
                vecStart,
                vecEnd,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                null
            )
        );

        if (result.getType() == HitResult.Type.BLOCK)
        {
            distance = vecStart.distanceTo(result.getLocation());
            vecEnd = vecStart.add(vecDir.scale(distance));
        }

        // Check for entities
        double xStretch = Math.abs(vecDir.x) > 0.25 ? 0.0 : 1.0;
        double yStretch = Math.abs(vecDir.y) > 0.25 ? 0.0 : 1.0;
        double zStretch = Math.abs(vecDir.z) > 0.25 ? 0.0 : 1.0;

        AABB bigBox = new AABB(
            Math.min(vecStart.x, vecEnd.x) - 0.375 * xStretch,
            Math.min(vecStart.y, vecEnd.y) - 0.375 * yStretch,
            Math.min(vecStart.z, vecEnd.z) - 0.375 * zStretch,
            Math.max(vecStart.x, vecEnd.x) + 0.375 * xStretch,
            Math.max(vecStart.y, vecEnd.y) + 0.375 * yStretch,
            Math.max(vecStart.z, vecEnd.z) + 0.375 * zStretch
        );

        Entity closest = null;
        double closestDist = 99.0;

        List<Entity> entities = world.getEntities(
            (Entity) null,
            bigBox,
            entity -> entity.isAlive() && entity.isPickable()
        );

        for (Entity entity : entities)
        {
            AABB littleBox = entity.getBoundingBox();

            if (littleBox.contains(vecStart))
            {
                closest = entity;
                closestDist = 0.0;
                continue;
            }

            var intersection = littleBox.clip(vecStart, vecEnd);

            if (intersection.isPresent())
            {
                double dist = vecStart.distanceTo(intersection.get());

                if (closest == null || dist <= closestDist)
                {
                    closest = entity;
                    closestDist = dist;
                }
            }
            else if (littleBox.intersects(bigBox))
            {
                if (closest == null)
                {
                    closest = entity;
                    closestDist = distance;
                }
            }
        }

        if (closest != null && closestDist <= distance)
        {
            Vec3 closestPos = vecStart.add(vecDir.scale(closestDist));
            return Pair.of(closest, closestPos);
        }

        return null;
    }

    public static void dropItemStack(
        @Nonnull ItemStack stack,
        Level world,
        BlockPos pos
    )
    {
        dropItemStack(stack, world, pos, null);
    }

    public static void dropItemStack(
        @Nonnull ItemStack stack,
        Level world,
        BlockPos pos,
        Direction direction
    )
    {
        double xDir;
        double yDir;
        double zDir;

        if (direction != null)
        {
            xDir = direction.getStepX();
            yDir = direction.getStepY();
            zDir = direction.getStepZ();
        }
        else
        {
            xDir = 0.0;
            yDir = 0.0;
            zDir = 0.0;
        }

        double xPos = pos.getX() + 0.5 + xDir * 0.4;
        double yPos = pos.getY() + 0.5 + yDir * 0.4;
        double zPos = pos.getZ() + 0.5 + zDir * 0.4;

        dropItemStack(
            stack,
            world,
            xPos,
            yPos,
            zPos,
            xDir,
            yDir,
            zDir
        );
    }

    public static void dropItemStack(
        @Nonnull ItemStack stack,
        Level world,
        double xPos,
        double yPos,
        double zPos
    )
    {
        dropItemStack(
            stack,
            world,
            xPos,
            yPos,
            zPos,
            0.0,
            0.0,
            0.0
        );
    }

    public static void dropItemStack(
        @Nonnull ItemStack stack,
        Level world,
        double xPos,
        double yPos,
        double zPos,
        double xDir,
        double yDir,
        double zDir
    )
    {
        ItemEntity entityItem = new ItemEntity(
            world,
            xPos,
            yPos,
            zPos,
            stack.copy()
        );

        entityItem.setDeltaMovement(
            xDir * 0.7 + world.random.nextFloat() * 0.2 - 0.1,
            yDir * 0.7 + world.random.nextFloat() * 0.2 - 0.1,
            zDir * 0.7 + world.random.nextFloat() * 0.2 - 0.1
        );

        entityItem.setDefaultPickUpDelay();
        world.addFreshEntity(entityItem);
    }
}