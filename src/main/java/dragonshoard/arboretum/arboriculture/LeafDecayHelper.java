
package dragonshoard.arboretum.arboriculture;

import dragonshoard.arboretum.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.arboretum.arboriculture.blocks.BlockForestryLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class LeafDecayHelper {

    private static final byte SUSTAINS_LEAVES = 0;
    private static final byte NOT_SUSTAINS_LEAVES = -1;
    private static final byte IS_LEAVES = -2;

    private static final int RADIUS = 4;
    private static final int ARRAY_SIZE = RADIUS * 2 + 1;
    private static final int ARRAY_OFFSET = RADIUS;
    private static final int MAX_LEAF_DISTANCE = 8;

    private LeafDecayHelper() {
    }

    /**
     * Based on vanilla leaf decay, but allows leaves to remain connected
     * to a trunk through a longer chain of leaves.
     */
    public static void leafDecay(
            BlockAbstractLeaves leaves,
            Level level,
            BlockPos pos) {

        if (level.isClientSide) {
            return;
        }

        BlockState state = level.getBlockState(pos);

        if (!state.hasProperty(BlockAbstractLeaves.DECAYABLE)
                || !state.hasProperty(BlockAbstractLeaves.CHECK_DECAY)) {
            return;
        }

        // Forestry's non-decayable leaves are decorative leaves.
        if (!state.getValue(BlockAbstractLeaves.DECAYABLE)) {
            state = state.setValue(BlockAbstractLeaves.DECAYABLE, true);
            level.setBlock(pos, state, 3);
        }

        if (!state.getValue(BlockAbstractLeaves.CHECK_DECAY)
                || !state.getValue(BlockAbstractLeaves.DECAYABLE)) {
            return;
        }

        BlockPos minPos = pos.offset(-RADIUS - 1, -RADIUS - 1, -RADIUS - 1);
        BlockPos maxPos = pos.offset(RADIUS + 1, RADIUS + 1, RADIUS + 1);

        // Do not inspect unloaded chunks.
        if (!level.hasChunksAt(minPos, maxPos)) {
            return;
        }

        // Local storage avoids sharing decay calculations between ticks.
        byte[][][] decayValues =
                new byte[ARRAY_SIZE][ARRAY_SIZE][ARRAY_SIZE];

        // Classify nearby blocks.
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = -RADIUS; y <= RADIUS; y++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {

                    BlockPos checkPos = pos.offset(x, y, z);
                    BlockState checkState = level.getBlockState(checkPos);

                    int arrayX = x + ARRAY_OFFSET;
                    int arrayY = y + ARRAY_OFFSET;
                    int arrayZ = z + ARRAY_OFFSET;

                    if (checkState.is(BlockTags.LOGS)
                            || checkState.getBlock() instanceof BlockForestryLog<?>) {
                        decayValues[arrayX][arrayY][arrayZ] =
                                SUSTAINS_LEAVES;
                    } else if (checkState.is(BlockTags.LEAVES)
                            || checkState.getBlock() instanceof BlockAbstractLeaves) {
                        decayValues[arrayX][arrayY][arrayZ] =
                                IS_LEAVES;
                    } else {
                        decayValues[arrayX][arrayY][arrayZ] =
                                NOT_SUSTAINS_LEAVES;
                    }
                }
            }
        }

        // Spread support through connected leaves, up to distance 8.
        for (byte distance = 1;
                distance <= MAX_LEAF_DISTANCE;
                distance++) {

            for (int x = -RADIUS; x <= RADIUS; x++) {
                for (int y = -RADIUS; y <= RADIUS; y++) {
                    for (int z = -RADIUS; z <= RADIUS; z++) {

                        int arrayX = x + ARRAY_OFFSET;
                        int arrayY = y + ARRAY_OFFSET;
                        int arrayZ = z + ARRAY_OFFSET;

                        if (decayValues[arrayX][arrayY][arrayZ]
                                != distance - 1) {
                            continue;
                        }

                        spreadToLeaf(decayValues,
                                arrayX - 1, arrayY, arrayZ, distance);
                        spreadToLeaf(decayValues,
                                arrayX + 1, arrayY, arrayZ, distance);
                        spreadToLeaf(decayValues,
                                arrayX, arrayY - 1, arrayZ, distance);
                        spreadToLeaf(decayValues,
                                arrayX, arrayY + 1, arrayZ, distance);
                        spreadToLeaf(decayValues,
                                arrayX, arrayY, arrayZ - 1, distance);
                        spreadToLeaf(decayValues,
                                arrayX, arrayY, arrayZ + 1, distance);
                    }
                }
            }
        }

        byte sustainValue =
                decayValues[ARRAY_OFFSET][ARRAY_OFFSET][ARRAY_OFFSET];

        if (sustainValue >= 0) {
            // The leaves are connected to a supporting trunk.
            level.setBlock(
                    pos,
                    state.setValue(BlockAbstractLeaves.CHECK_DECAY, false),
                    3);
        } else {
            // No supporting trunk was found.
            leaves.dropResources(state, level, pos);
            level.removeBlock(pos, false);
        }
    }

    private static void spreadToLeaf(
            byte[][][] decayValues,
            int x,
            int y,
            int z,
            byte distance) {

        if (x < 0 || x >= ARRAY_SIZE
                || y < 0 || y >= ARRAY_SIZE
                || z < 0 || z >= ARRAY_SIZE) {
            return;
        }

        if (decayValues[x][y][z] == IS_LEAVES) {
            decayValues[x][y][z] = distance;
        }
    }
}
