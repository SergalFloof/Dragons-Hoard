
package dragonshoard.core.util.data;

import net.minecraft.core.Direction;

public final class FaceDistance {

    public final Direction direction;
    public final int distance;

    public FaceDistance(Direction.Axis axis, int distance) {
        this.direction = Direction.fromAxisAndDirection(
                axis,
                distance > 0
                        ? Direction.AxisDirection.POSITIVE
                        : Direction.AxisDirection.NEGATIVE
        );
        this.distance = Math.abs(distance);
    }

    public FaceDistance(Direction direction, int distance) {
        this.direction = direction;
        this.distance = distance;
    }

    @Override
    public int hashCode() {
        int result = 1;
        result = 31 * result + (direction == null ? 0 : direction.hashCode());
        result = 31 * result + distance;
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        FaceDistance other = (FaceDistance) obj;
        return direction == other.direction && distance == other.distance;
    }

    @Override
    public String toString() {
        return "FaceDistance [direction=" + direction + ", distance=" + distance + "]";
    }
}
