
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.arboriculture.worldgen.ITreeBlockType;
import dragonshoard.forestry.core.utils.VectUtil;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenUtils {

    public static int randBetween(RandomSource random, int a, int b) {
        return a + random.nextInt(b - a);
    }

    public static float randBetween(RandomSource random, float a, float b) {
        return a + random.nextFloat() * (b - a);
    }

    /**
     * Uses the tree's starting position and girth to calculate
     * the center of the cylinder.
     */
    public static void generateCylinderFromTreeStartPos(
            Level level,
            RandomSource random,
            ITreeBlockType block,
            BlockPos startPos,
            int girth,
            float radius,
            int height,
            float bushiness,
            WorldGenHelper.EnumReplaceMode replace
    ) {
        generateCylinderFromPos(
                level,
                random,
                block,
                startPos.offset(girth / 2, 0, girth / 2),
                radius,
                height,
                bushiness,
                replace
        );
    }

    /**
     * The center is the bottom middle of the cylinder.
     *
     * Generates from top to bottom to reduce lighting updates.
     */
    public static void generateCylinderFromPos(
            Level level,
            RandomSource random,
            ITreeBlockType block,
            BlockPos center,
            float radius,
            int height,
            float bushiness,
            WorldGenHelper.EnumReplaceMode replace
    ) {
        BlockPos start = BlockPos.containing(
                center.getX() - radius,
                center.getY(),
                center.getZ() - radius
        );

        for (int x = 0; x < radius * 2 + 1; x++) {
            for (int y = height - 1; y >= 0; y--) {
                for (int z = 0; z < radius * 2 + 1; z++) {

                    BlockPos position = start.offset(x, y, z);

                    Vec3i treeCenter = new Vec3i(
                            center.getX(),
                            position.getY(),
                            center.getZ()
                    );

                    double distanceSquared = position.distSqr(treeCenter);

                    if (distanceSquared <= radius * radius + 0.01) {
                        if (distanceSquared < radius * radius - (0.5F * 0.5F)
                                || random.nextFloat() >= bushiness) {

                            Direction direction = VectUtil.direction(
                                    position,
                                    treeCenter
                            );

                            block.setDirection(direction);

                            WorldGenHelper.addBlock(
                                    level,
                                    position,
                                    block,
                                    replace
                            );
                        }
                    }
                }
            }
        }
    }
}
