
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class WorldGenEbony extends WorldGenTree {

    public WorldGenEbony(ITreeGenData tree) {
        super(tree, 10, 4);
    }

    @Override
    public Set<BlockPos> generateTrunk(
            Level level,
            RandomSource random,
            TreeBlockTypeLog wood,
            BlockPos startPos) {

        int trunksGenerated = 0;

        for (int x = 0; x < girth; x++) {
            for (int z = 0; z < girth; z++) {
                if (random.nextFloat() < 0.6f) {
                    for (int y = 0; y < height; y++) {
                        WorldGenHelper.addBlock(
                                level,
                                startPos.offset(x, y, z),
                                wood,
                                WorldGenHelper.EnumReplaceMode.ALL
                        );

                        if (y > height / 2
                                && random.nextFloat() < 0.1f * (10.0f / height)) {
                            break;
                        }
                    }

                    trunksGenerated++;
                } else {
                    for (int i = 0; i < 1; i++) {
                        level.setBlock(
                                new BlockPos(x, i, z),
                                Blocks.AIR.defaultBlockState(),
                                3
                        );
                    }
                }
            }
        }

        // Generate a backup trunk if none were generated.
        if (trunksGenerated <= 0) {
            WorldGenHelper.generateTreeTrunk(
                    level,
                    random,
                    wood,
                    startPos,
                    height,
                    1,
                    0,
                    0.6f,
                    null,
                    0
            );
        }

        return Collections.emptySet();
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos) {

        for (int times = 0; times < 2 * height; times++) {
            int h = 2 * girth + random.nextInt(height - girth);

            if (random.nextBoolean() && h < height / 2) {
                h = height / 2 + random.nextInt(height / 2);
            }

            int xOffset = random.nextInt(girth);
            int zOffset = random.nextInt(girth);

            BlockPos center = startPos.offset(xOffset, h, zOffset);
            int radius = 1 + random.nextInt(girth);

            WorldGenHelper.generateSphere(
                    level,
                    center,
                    radius,
                    leaf,
                    WorldGenHelper.EnumReplaceMode.AIR
            );
        }
    }
}
