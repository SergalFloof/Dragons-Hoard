
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenAcacia extends WorldGenTree {

    public WorldGenAcacia(ITreeGenData tree) {
        super(tree, 5, 2);
    }

    @Override
    public Set<BlockPos> generateTrunk(
            Level level,
            RandomSource random,
            TreeBlockTypeLog wood,
            BlockPos startPos) {

        WorldGenHelper.Direction leanDirection =
                WorldGenHelper.Direction.getRandom(random);

        float leanAmount = height / 4.0f;

        Set<BlockPos> treeTops = WorldGenHelper.generateTreeTrunk(
                level,
                random,
                wood,
                startPos,
                height,
                girth,
                0,
                0,
                leanDirection.facing,
                leanAmount
        );

        if (height > 5 && random.nextBoolean()) {
            WorldGenHelper.Direction branchDirection =
                    WorldGenHelper.Direction.getRandomOther(
                            random,
                            leanDirection
                    );

            Set<BlockPos> treeTops2 = WorldGenHelper.generateTreeTrunk(
                    level,
                    random,
                    wood,
                    startPos,
                    Math.round(height * 0.66f),
                    girth,
                    0,
                    0,
                    branchDirection.facing,
                    leanAmount
            );

            treeTops.addAll(treeTops2);
        }

        Set<BlockPos> branchEnds = new HashSet<>();

        for (BlockPos treeTop : treeTops) {
            int xOffset = treeTop.getX();
            int yOffset = treeTop.getY() - startPos.getY() + 1;
            int zOffset = treeTop.getZ();

            float canopyMultiplier =
                    (1.5f * height - yOffset + 2) / 4.0f;

            int canopyThickness = Math.max(
                    1,
                    Math.round(yOffset / 10.0f)
            );

            branchEnds.add(new BlockPos(
                    xOffset,
                    startPos.getY() + yOffset--,
                    zOffset
            ));

            yOffset--;

            float canopyWidth = random.nextBoolean() ? 3.0f : 2.5f;

            int radius = Math.round(
                    canopyMultiplier * canopyWidth - 4
            );

            BlockPos pos = new BlockPos(
                    xOffset,
                    startPos.getY() + yOffset - canopyThickness,
                    zOffset
            );

            branchEnds.addAll(WorldGenHelper.generateBranches(
                    level,
                    random,
                    wood,
                    pos,
                    girth,
                    0.0f,
                    0.1f,
                    radius,
                    2,
                    1.0f
            ));
        }

        return branchEnds;
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos) {

        for (BlockPos branchEnd : branchEnds) {
            int leafSpawn = branchEnd.getY() - startPos.getY();

            int canopyThickness = Math.max(
                    1,
                    Math.round(leafSpawn / 10.0f)
            );

            float canopyMultiplier =
                    (1.5f * height - leafSpawn + 2) / 4.0f;

            float canopyWidth = random.nextBoolean() ? 1.0f : 1.5f;

            BlockPos center = new BlockPos(
                    branchEnd.getX(),
                    leafSpawn - canopyThickness + 1 + startPos.getY(),
                    branchEnd.getZ()
            );

            float radius = Math.max(
                    1,
                    canopyMultiplier * canopyWidth + girth
            );

            WorldGenHelper.generateCylinderFromPos(
                    level,
                    leaf,
                    center,
                    radius,
                    canopyThickness,
                    WorldGenHelper.EnumReplaceMode.AIR
            );
        }
    }
}
