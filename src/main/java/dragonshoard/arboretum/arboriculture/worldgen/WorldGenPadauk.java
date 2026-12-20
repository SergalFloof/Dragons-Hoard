
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenPadauk extends WorldGenTree {

    public WorldGenPadauk(ITreeGenData tree) {
        super(tree, 6, 6);
    }

    @Override
    public Set<BlockPos> generateTrunk(Level level, RandomSource random, TreeBlockTypeLog wood, BlockPos startPos) {
        WorldGenHelper.generateTreeTrunk(
            level, random, wood, startPos, height, girth, 0, 0, null, 0
        );

        int branchSpawn = height - 2;

        int count = 0;
        int max = 3;
        int min = 1;
        int canopyHeight = random.nextInt(max - min + 1) + min;

        while (branchSpawn > 3 && count < canopyHeight) {
            count++;

            // Random trunk branches.
            for (int i = 0; i < girth * 4; i++) {
                if (random.nextBoolean()) {
                    int[] offsets = {-1, 1};
                    int offsetValue = offsets[random.nextInt(offsets.length)];

                    int maxBranchLength = 3;
                    int branchLength = random.nextInt(maxBranchLength + 1);

                    Direction[] directions = {
                        Direction.NORTH,
                        Direction.EAST
                    };

                    Direction directionValue = directions[random.nextInt(directions.length)];
                    int branchSpawnY = branchSpawn;

                    for (int j = 1; j < branchLength + 1; j++) {
                        if (j == branchLength && random.nextBoolean()) {
                            // Add some variation to the branch ends.
                            branchSpawnY += 1;
                        }

                        wood.setDirection(directionValue);

                        if (directionValue == Direction.NORTH) {
                            WorldGenHelper.addBlock(
                                level,
                                startPos.offset(0, branchSpawnY, j * offsetValue),
                                wood,
                                WorldGenHelper.EnumReplaceMode.ALL
                            );
                        } else if (directionValue == Direction.EAST) {
                            WorldGenHelper.addBlock(
                                level,
                                startPos.offset(j * offsetValue, branchSpawnY, 0),
                                wood,
                                WorldGenHelper.EnumReplaceMode.ALL
                            );
                        }
                    }
                }
            }
        }

        return Collections.emptySet();
    }

    @Override
    protected void generateLeaves(
        Level level,
        RandomSource random,
        TreeBlockTypeLeaf leaf,
        List<BlockPos> branchEnds,
        BlockPos startPos
    ) {
        int leafSpawn = height + 1;

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 1.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
            level, leaf, startPos.offset(0, leafSpawn--, 0),
            girth, 3.0f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
        );

        int count = 0;
        int max = 3;
        int min = 1;
        int canopyHeight = random.nextInt(max - min + 1) + min;

        while (leafSpawn > 3 && count < canopyHeight) {
            int yCenter = leafSpawn--;

            WorldGenHelper.generateCylinderFromTreeStartPos(
                level, leaf, startPos.offset(0, yCenter, 0),
                girth, 4.5f + girth, 1, WorldGenHelper.EnumReplaceMode.SOFT
            );

            count++;
        }
    }
}
