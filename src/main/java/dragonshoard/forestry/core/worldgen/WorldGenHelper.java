
package dragonshoard.forestry.core.worldgen;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.ITreeBlockType;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockType;
import dragonshoard.forestry.core.utils.VectUtil;

public class WorldGenHelper {

    public static boolean addBlock(
            Level level,
            BlockPos pos,
            ITreeBlockType type,
            EnumReplaceMode replaceMode) {

        if (!level.hasChunkAt(pos)) {
            return false;
        }

        BlockState blockState = level.getBlockState(pos);

        if (replaceMode.canReplace(blockState, level, pos)) {
            type.setBlock(level, pos);
            return true;
        }

        return false;
    }

    /**
     * Uses the tree's starting position and girth to calculate its center.
     */
    public static void generateCylinderFromTreeStartPos(
            Level level,
            ITreeBlockType block,
            BlockPos startPos,
            int girth,
            float radius,
            int height,
            EnumReplaceMode replace) {

        generateCylinderFromPos(
                level,
                block,
                startPos.offset(girth / 2, 0, girth / 2),
                radius,
                height,
                replace);
    }

    /**
     * The center is the bottom middle of the cylinder.
     */
    public static void generateCylinderFromPos(
            Level level,
            ITreeBlockType block,
            BlockPos center,
            float radius,
            int height,
            EnumReplaceMode replace) {

        BlockPos start = BlockPos.containing(
                center.getX() - radius,
                center.getY(),
                center.getZ() - radius);

        for (int x = 0; x < radius * 2 + 1; x++) {
            for (int y = height - 1; y >= 0; y--) {
                for (int z = 0; z < radius * 2 + 1; z++) {
                    BlockPos position = start.offset(x, y, z);

                    Vec3i treeCenter = new Vec3i(
                            center.getX(),
                            position.getY(),
                            center.getZ());

                    if (position.distToCenterSqr(
                            treeCenter.getX() + 0.5,
                            treeCenter.getY() + 0.5,
                            treeCenter.getZ() + 0.5)
                            <= radius * radius + 0.01) {

                        net.minecraft.core.Direction direction =
                                VectUtil.direction(position, treeCenter);

                        block.setDirection(direction);
                        addBlock(level, position, block, replace);
                    }
                }
            }
        }
    }

    public static void generateCircleFromTreeStartPos(
            Level level,
            RandomSource rand,
            BlockPos startPos,
            int girth,
            float radius,
            int width,
            int height,
            ITreeBlockType block,
            float chance,
            EnumReplaceMode replace) {

        generateCircle(
                level,
                rand,
                startPos.offset(girth / 2, 0, girth / 2),
                radius,
                width,
                height,
                block,
                chance,
                replace);
    }

    public static void generateCircle(
            Level level,
            RandomSource rand,
            BlockPos center,
            float radius,
            int width,
            int height,
            ITreeBlockType block,
            float chance,
            EnumReplaceMode replace) {

        Vec3i start = new Vec3i(
                (int) (center.getX() - radius),
                center.getY(),
                (int) (center.getZ() - radius));

        Vec3i area = new Vec3i(
                (int) (radius * 2 + 1),
                height,
                (int) (radius * 2 + 1));

        for (int x = start.getX(); x < start.getX() + area.getX(); x++) {
            for (int y = start.getY() + area.getY() - 1; y >= start.getY(); y--) {
                for (int z = start.getZ(); z < start.getZ() + area.getZ(); z++) {

                    if (rand.nextFloat() > chance) {
                        continue;
                    }

                    double dx = x - center.getX();
                    double dz = z - center.getZ();
                    double distance = Math.sqrt(dx * dx + dz * dz);

                    if (radius - width - 0.01 < distance
                            && distance <= radius + 0.01) {

                        addBlock(level, new BlockPos(x, y, z), block, replace);
                    }
                }
            }
        }
    }

    public static void generateSphereFromTreeStartPos(
            Level level,
            BlockPos startPos,
            int girth,
            int radius,
            ITreeBlockType block,
            EnumReplaceMode replace) {

        generateSphere(
                level,
                startPos.offset(girth / 2, 0, girth / 2),
                radius,
                block,
                replace);
    }

    public static void generateSphere(
            Level level,
            BlockPos center,
            int radius,
            ITreeBlockType block,
            EnumReplaceMode replace) {

        Vec3i start = new Vec3i(
                center.getX() - radius,
                center.getY() - radius,
                center.getZ() - radius);

        Vec3i area = new Vec3i(
                radius * 2 + 1,
                radius * 2 + 1,
                radius * 2 + 1);

        for (int x = start.getX(); x < start.getX() + area.getX(); x++) {
            for (int y = start.getY() + area.getY() - 1; y >= start.getY(); y--) {
                for (int z = start.getZ(); z < start.getZ() + area.getZ(); z++) {

                    if (center.distToCenterSqr(x + 0.5, y + 0.5, z + 0.5)
                            <= (radius + 0.01) * (radius + 0.01)) {

                        addBlock(level, new BlockPos(x, y, z), block, replace);
                    }
                }
            }
        }
    }

    /**
     * Returns a set of trunk top coordinates.
     */
    public static Set<BlockPos> generateTreeTrunk(
            Level level,
            RandomSource rand,
            ITreeBlockType wood,
            BlockPos startPos,
            int height,
            int girth,
            int yStart,
            float vinesChance,
            @Nullable net.minecraft.core.Direction leanDirection,
            float leanScale) {

        Set<BlockPos> treeTops = new HashSet<>();

        final int leanStartY = (int) Math.floor(height * 0.33f);

        int prevXOffset = 0;
        int prevZOffset = 0;

        int leanX = 0;
        int leanZ = 0;

        if (leanDirection != null) {
            leanX = leanDirection.getStepX();
            leanZ = leanDirection.getStepZ();
        }

        for (int x = 0; x < girth; x++) {
            for (int z = 0; z < girth; z++) {
                for (int y = height - 1; y >= yStart; y--) {

                    float lean;

                    if (y < leanStartY) {
                        lean = 0;
                    } else {
                        lean = leanScale * (y - leanStartY)
                                / (height - leanStartY);
                    }

                    int xOffset = (int) Math.floor(leanX * lean);
                    int zOffset = (int) Math.floor(leanZ * lean);

                    if (xOffset != prevXOffset || zOffset != prevZOffset) {
                        prevXOffset = xOffset;
                        prevZOffset = zOffset;

                        if (y > 0) {
                            if (leanDirection != null) {
                                wood.setDirection(leanDirection);
                            }

                            addBlock(
                                    level,
                                    startPos.offset(x + xOffset, y - 1, z + zOffset),
                                    wood,
                                    EnumReplaceMode.ALL);

                            wood.setDirection(net.minecraft.core.Direction.UP);
                        }
                    }

                    BlockPos pos = startPos.offset(
                            x + xOffset,
                            y,
                            z + zOffset);

                    addBlock(level, pos, wood, EnumReplaceMode.ALL);
                    addVines(level, rand, pos, vinesChance);

                    if (y + 1 == height) {
                        treeTops.add(pos);
                    }
                }
            }
        }

        return treeTops;
    }

    protected static void addVines(
            Level level,
            RandomSource rand,
            BlockPos pos,
            float chance) {

        if (chance <= 0) {
            return;
        }

        if (rand.nextFloat() < chance) {
            BlockState blockState = Blocks.VINE.defaultBlockState()
                    .setValue(VineBlock.EAST, true);

            addBlock(
                    level,
                    pos.west(),
                    new TreeBlockType(blockState),
                    EnumReplaceMode.AIR);
        }

        if (rand.nextFloat() < chance) {
            BlockState blockState = Blocks.VINE.defaultBlockState()
                    .setValue(VineBlock.WEST, true);

            addBlock(
                    level,
                    pos.east(),
                    new TreeBlockType(blockState),
                    EnumReplaceMode.AIR);
        }

        if (rand.nextFloat() < chance) {
            BlockState blockState = Blocks.VINE.defaultBlockState()
                    .setValue(VineBlock.SOUTH, true);

            addBlock(
                    level,
                    pos.north(),
                    new TreeBlockType(blockState),
                    EnumReplaceMode.AIR);
        }

        if (rand.nextFloat() < chance) {
            BlockState blockState = Blocks.VINE.defaultBlockState()
                    .setValue(VineBlock.NORTH, true);

            addBlock(
                    level,
                    pos.south(),
                    new TreeBlockType(blockState),
                    EnumReplaceMode.AIR);
        }
    }

    public static void generatePods(
            ITreeGenData tree,
            Level level,
            RandomSource rand,
            BlockPos startPos,
            int height,
            int minHeight,
            int girth,
            EnumReplaceMode replaceMode) {

        for (int y = height - 1; y >= minHeight; y--) {
            for (int x = 0; x < girth; x++) {
                for (int z = 0; z < girth; z++) {

                    if (x > 0 && x < girth && z > 0 && z < girth) {
                        continue;
                    }

                    trySpawnFruitBlock(
                            tree, level, rand,
                            startPos.offset(x + 1, y, z), replaceMode);

                    trySpawnFruitBlock(
                            tree, level, rand,
                            startPos.offset(x - 1, y, z), replaceMode);

                    trySpawnFruitBlock(
                            tree, level, rand,
                            startPos.offset(x, y, z + 1), replaceMode);

                    trySpawnFruitBlock(
                            tree, level, rand,
                            startPos.offset(x, y, z - 1), replaceMode);
                }
            }
        }
    }

    private static void trySpawnFruitBlock(
            ITreeGenData tree,
            Level level,
            RandomSource rand,
            BlockPos pos,
            EnumReplaceMode replaceMode) {

        BlockState blockState = level.getBlockState(pos);

        if (replaceMode.canReplace(blockState, level, pos)) {
            tree.trySpawnFruitBlock(level, rand, pos);
        }
    }

    public static void generateSupportStems(
            ITreeBlockType wood,
            Level level,
            RandomSource rand,
            BlockPos startPos,
            int height,
            int girth,
            float chance,
            float maxHeight) {

        final int min = -1;
        final int max = girth;

        for (int x = min; x <= max; x++) {
            for (int z = min; z <= max; z++) {

                if ((x == min && z == min)
                        || (x == max && z == max)
                        || (x == min && z == max)
                        || (x == max && z == min)) {
                    continue;
                }

                int stemHeight = rand.nextInt(
                        Math.round(height * maxHeight));

                if (rand.nextFloat() < chance) {
                    for (int y = 0; y < stemHeight; y++) {
                        addBlock(
                                level,
                                startPos.offset(x, y, z),
                                wood,
                                EnumReplaceMode.SOFT);
                    }
                }
            }
        }
    }

    public static Set<BlockPos> generateBranches(
            final Level level,
            final RandomSource rand,
            final ITreeBlockType wood,
            final BlockPos startPos,
            final int girth,
            final float spreadY,
            final float spreadXZ,
            int radius,
            final int count,
            final float chance) {

        Set<BlockPos> branchEnds = new HashSet<>();

        if (radius < 1) {
            radius = 1;
        }

        for (final net.minecraft.core.Direction branchDirection
                : net.minecraft.core.Direction.Plane.HORIZONTAL) {

            wood.setDirection(branchDirection);

            BlockPos branchStart = startPos;

            int offsetX = branchDirection.getStepX();
            int offsetZ = branchDirection.getStepZ();

            if (offsetX > 0) {
                branchStart = branchStart.offset(girth - 1, 0, 0);
            }

            if (offsetZ > 0) {
                branchStart = branchStart.offset(0, 0, girth - 1);
            }

            for (int i = 0; i < count; i++) {
                if (rand.nextFloat() > chance) {
                    continue;
                }

                int y = 0;
                int x = 0;
                int z = 0;

                BlockPos branchEnd = null;

                for (int r = 0; r < radius; r++) {
                    if (rand.nextFloat() < spreadY) {
                        y++;
                        wood.setDirection(net.minecraft.core.Direction.UP);
                    } else {
                        if (rand.nextFloat() < spreadXZ) {
                            if (branchDirection.getAxis()
                                    == net.minecraft.core.Direction.Axis.Z) {

                                if (rand.nextBoolean()) {
                                    x++;
                                } else {
                                    x--;
                                }

                                wood.setDirection(net.minecraft.core.Direction.EAST);

                            } else if (branchDirection.getAxis()
                                    == net.minecraft.core.Direction.Axis.X) {

                                if (rand.nextBoolean()) {
                                    z++;
                                } else {
                                    z--;
                                }

                                wood.setDirection(net.minecraft.core.Direction.SOUTH);
                            }
                        } else {
                            x += offsetX;
                            z += offsetZ;
                            wood.setDirection(branchDirection);
                        }
                    }

                    BlockPos pos = branchStart.offset(x, y, z);

                    if (addBlock(level, pos, wood, EnumReplaceMode.SOFT)) {
                        branchEnd = pos;
                    } else {
                        break;
                    }
                }

                if (branchEnd != null) {
                    branchEnds.add(branchEnd);
                }
            }
        }

        return branchEnds;
    }

    public enum EnumReplaceMode {

        AIR {
            @Override
            public boolean canReplace(
                    BlockState blockState,
                    Level level,
                    BlockPos pos) {

                return level.isEmptyBlock(pos);
            }
        },

        ALL {
            @Override
            public boolean canReplace(
                    BlockState blockState,
                    Level level,
                    BlockPos pos) {

                return true;
            }
        },

        SOFT {
            @Override
            public boolean canReplace(
                    BlockState blockState,
                    Level level,
                    BlockPos pos) {

                return blockState.canBeReplaced();
            }
        };

        public abstract boolean canReplace(
                BlockState blockState,
                Level level,
                BlockPos pos);
    }

    /**
     * Legacy Forestry direction wrapper.
     * Minecraft-facing methods use net.minecraft.core.Direction directly.
     */
    public enum Direction {

        NORTH(net.minecraft.core.Direction.NORTH),
        SOUTH(net.minecraft.core.Direction.SOUTH),
        WEST(net.minecraft.core.Direction.WEST),
        EAST(net.minecraft.core.Direction.EAST);

        public final net.minecraft.core.Direction facing;

        Direction(net.minecraft.core.Direction facing) {
            this.facing = facing;
        }

        public static Direction getRandom(RandomSource random) {
            return values()[random.nextInt(values().length)];
        }

        public static Direction getRandomOther(
        		RandomSource random,
                Direction direction) {

            EnumSet<Direction> directions = EnumSet.allOf(Direction.class);
            directions.remove(direction);

            int size = directions.size();

            return directions.toArray(new Direction[size])[random.nextInt(size)];
        }
    }
}
