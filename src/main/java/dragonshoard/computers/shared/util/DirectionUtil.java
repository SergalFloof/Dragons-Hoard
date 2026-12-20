package dragonshoard.computers.shared.util;

import dragonshoard.computers.shared.common.IDirectionalTile;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class DirectionUtil
{
    public static Direction rotateRight(Direction dir)
    {
        if (dir.getAxis() != Direction.Axis.Y)
        {
            return dir.getClockWise();
        }

        return dir;
    }

    public static Direction rotateLeft(Direction dir)
    {
        if (dir.getAxis() != Direction.Axis.Y)
        {
            return dir.getCounterClockWise();
        }

        return dir;
    }

    public static Direction rotate180(Direction dir)
    {
        if (dir.getAxis() != Direction.Axis.Y)
        {
            return dir.getOpposite();
        }

        return dir;
    }

    public static int toLocal(IDirectionalTile directional, Direction dir)
    {
        Direction front = directional.getDirection();

        if (front.getAxis() == Direction.Axis.Y)
        {
            front = Direction.NORTH;
        }

        Direction back = rotate180(front);
        Direction left = rotateLeft(front);
        Direction right = rotateRight(front);

        if (dir == front)
        {
            return 3;
        }
        else if (dir == back)
        {
            return 2;
        }
        else if (dir == left)
        {
            return 5;
        }
        else if (dir == right)
        {
            return 4;
        }
        else if (dir == Direction.UP)
        {
            return 1;
        }

        return 0;
    }

    public static Direction fromEntityRot(LivingEntity player)
    {
        int rot = Mth.floor((player.getYRot() / 90.0f) + 0.5f) & 0x3;

        switch (rot)
        {
            case 0:
                return Direction.SOUTH;
            case 1:
                return Direction.WEST;
            case 2:
                return Direction.NORTH;
            case 3:
                return Direction.EAST;
            default:
                return Direction.NORTH;
        }
    }

    public static float toYawAngle(Direction dir)
    {
        switch (dir)
        {
            case NORTH:
                return 180.0f;
            case SOUTH:
                return 0.0f;
            case WEST:
                return 90.0f;
            case EAST:
                return 270.0f;
            default:
                return 0.0f;
        }
    }

    public static float toPitchAngle(Direction dir)
    {
        switch (dir)
        {
            case DOWN:
                return 90.0f;
            case UP:
                return 270.0f;
            default:
                return 0.0f;
        }
    }
}