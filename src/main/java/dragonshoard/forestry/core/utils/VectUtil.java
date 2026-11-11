
package dragonshoard.forestry.core.utils;

import com.google.common.collect.AbstractIterator;

import javax.annotation.Nullable;
import java.util.Iterator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public final class VectUtil {

    private VectUtil() {
    }

    public static BlockPos getRandomPositionInArea(RandomSource random, Vec3i area) {
        int x = random.nextInt(area.getX());
        int y = random.nextInt(area.getY());
        int z = random.nextInt(area.getZ());

        return new BlockPos(x, y, z);
    }

    public static BlockPos add(Vec3i... vectors) {
        int x = 0;
        int y = 0;
        int z = 0;

        for (Vec3i vector : vectors) {
            x += vector.getX();
            y += vector.getY();
            z += vector.getZ();
        }

        return new BlockPos(x, y, z);
    }

    public static BlockPos scale(Vec3i vector, float factor) {
        return new BlockPos(
                (int) (vector.getX() * factor),
                (int) (vector.getY() * factor),
                (int) (vector.getZ() * factor));
    }

    public static Direction direction(Vec3i a, Vec3i b) {
        int x = Math.abs(a.getX() - b.getX());
        int y = Math.abs(a.getY() - b.getY());
        int z = Math.abs(a.getZ() - b.getZ());
        int max = Math.max(x, Math.max(y, z));

        if (max == x) {
            return Direction.EAST;
        } else if (max == z) {
            return Direction.SOUTH;
        } else {
            return Direction.UP;
        }
    }

    public static Iterator<BlockPos.MutableBlockPos> getAllInBoxFromCenterMutable(
            Level level,
            BlockPos from,
            BlockPos center,
            BlockPos to) {

        BlockPos minPos = new BlockPos(
                Math.min(from.getX(), to.getX()),
                Math.min(from.getY(), to.getY()),
                Math.min(from.getZ(), to.getZ()));

        BlockPos maxPos = new BlockPos(
                Math.max(from.getX(), to.getX()),
                Math.max(from.getY(), to.getY()),
                Math.max(from.getZ(), to.getZ()));

        return new MutableBlockPosSpiralIterator(
                level, center, maxPos, minPos);
    }

    private static class MutableBlockPosSpiralIterator
            extends AbstractIterator<BlockPos.MutableBlockPos> {

        private final Level level;
        private final BlockPos center;
        private final BlockPos maxPos;
        private final BlockPos minPos;

        private int spiralLayer;
        private final int maxSpiralLayers;
        private int direction;

        @Nullable
        private BlockPos.MutableBlockPos theBlockPos;

        public MutableBlockPosSpiralIterator(
                Level level,
                BlockPos center,
                BlockPos maxPos,
                BlockPos minPos) {

            this.level = level;
            this.center = center;
            this.maxPos = maxPos;
            this.minPos = minPos;

            int xDiameter = maxPos.getX() - minPos.getX();
            int zDiameter = maxPos.getZ() - minPos.getZ();

            this.maxSpiralLayers = Math.max(xDiameter, zDiameter) / 2;
            this.spiralLayer = 1;
        }

        @Override
        @Nullable
        protected BlockPos.MutableBlockPos computeNext() {
            BlockPos.MutableBlockPos pos;

            do {
                pos = nextPos();
            } while (pos != null && (
                    pos.getX() > maxPos.getX()
                    || pos.getY() > maxPos.getY()
                    || pos.getZ() > maxPos.getZ()
                    || pos.getX() < minPos.getX()
                    || pos.getY() < minPos.getY()
                    || pos.getZ() < minPos.getZ()));

            return pos;
        }

        @Nullable
        protected BlockPos.MutableBlockPos nextPos() {
            if (this.theBlockPos == null) {
                this.theBlockPos = new BlockPos.MutableBlockPos(
                        center.getX(), maxPos.getY(), center.getZ());

                int y = Math.min(
                        this.maxPos.getY(),
                        this.level.getHeightmapPos(
                                Heightmap.Types.MOTION_BLOCKING,
                                this.theBlockPos).getY());

                this.theBlockPos.setY(y);
                return this.theBlockPos;
            } else if (spiralLayer > maxSpiralLayers) {
                return this.endOfData();
            } else {
                int x = this.theBlockPos.getX();
                int y = this.theBlockPos.getY();
                int z = this.theBlockPos.getZ();

                if (y > minPos.getY() && y > level.getMinBuildHeight()) {
                    y--;
                } else {
                    switch (direction) {
                        case 0:
                            ++x;
                            if (x == center.getX() + spiralLayer) {
                                ++direction;
                            }
                            break;

                        case 1:
                            ++z;
                            if (z == center.getZ() + spiralLayer) {
                                ++direction;
                            }
                            break;

                        case 2:
                            --x;
                            if (x == center.getX() - spiralLayer) {
                                ++direction;
                            }
                            break;

                        case 3:
                            --z;
                            if (z == center.getZ() - spiralLayer) {
                                direction = 0;
                                ++spiralLayer;
                            }
                            break;

                        default:
                            direction = 0;
                            break;
                    }

                    this.theBlockPos.set(x, y, z);

                    y = Math.min(
                            this.maxPos.getY(),
                            this.level.getHeightmapPos(
                                    Heightmap.Types.MOTION_BLOCKING,
                                    this.theBlockPos).getY());
                }

                return this.theBlockPos.set(x, y, z);
            }
        }
    }
}
