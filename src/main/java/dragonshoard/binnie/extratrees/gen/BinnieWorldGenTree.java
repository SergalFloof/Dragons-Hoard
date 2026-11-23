
package dragonshoard.binnie.extratrees.gen;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLeaf;
import dragonshoard.forestry.arboriculture.worldgen.TreeBlockTypeLog;
import dragonshoard.forestry.arboriculture.worldgen.WorldGenTree;
import dragonshoard.forestry.core.worldgen.WorldGenHelper;
import dragonshoard.forestry.core.worldgen.WorldGenHelper.EnumReplaceMode;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class BinnieWorldGenTree extends WorldGenTree {

    protected final ITreeGenData treeGen;

    protected final int minHeight;
    protected final int maxHeight;

    protected int requiredHeight;
    protected int heightVariation;

    protected final int minPodHeight;

    protected float bushiness;

    public BinnieWorldGenTree(
            ITreeGenData tree,
            int requiredHeight,
            int variation
    ) {
        super(tree, requiredHeight, variation);

        this.treeGen = tree;
        this.minHeight = 3;
        this.maxHeight = 80;
        this.requiredHeight = requiredHeight;
        this.heightVariation = variation;
        this.minPodHeight = 3;
        this.bushiness = 0.0F;
    }

    protected int randBetween(
            final int min,
            final int max,
            final RandomSource random
    ) {
        return min + random.nextInt(max - min);
    }

    protected float randBetween(
            final float min,
            final float max,
            final RandomSource random
    ) {
        return min + random.nextFloat() * (max - min);
    }

    protected int determineGirth(final int base) {
        return base;
    }

    protected int modifyByHeight(
            final int value,
            final int min,
            final int max
    ) {
        final int determined = Math.round(
                value * this.treeGen.getHeightModifier()
        );

        return Math.max(min, Math.min(determined, max));
    }

    /**
     * Returns the position where this tree can grow.
     */
    @Override
    @Nullable
    public BlockPos getValidGrowthPos(
            final Level level,
            final BlockPos pos
    ) {
        return this.treeGen.canGrow(
                level,
                pos,
                this.girth,
                this.height
        );
    }

    /**
     * Generates the trunk using the original Extra Trees column layout.
     */
    @Override
    public Set<BlockPos> generateTrunk(
            final Level level,
            final RandomSource random,
            final TreeBlockTypeLog wood,
            final BlockPos startPos
    ) {
        wood.setDirection(Direction.UP);

        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.girth; x++) {
                for (int z = 0; z < this.girth; z++) {
                    wood.setBlock(
                            level,
                            startPos.offset(
                                    x,
                                    this.height - y - 1,
                                    z
                            )
                    );
                }
            }
        }

        return Collections.emptySet();
    }

    /**
     * Generates the three layered leaf cylinders used by Extra Trees.
     */
    @Override
    protected void generateLeaves(
            final Level level,
            final RandomSource random,
            final TreeBlockTypeLeaf leaf,
            final List<BlockPos> branchEnds,
            final BlockPos startPos
    ) {
        float width = this.height * randBetween(
                0.35F,
                0.4F,
                random
        );

        if (width < 1.2F) {
            width = 1.55F;
        }

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, this.height, 0),
                this.girth,
                width - 1.0F,
                1,
                EnumReplaceMode.AIR
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, this.height - 1, 0),
                this.girth,
                width,
                1,
                EnumReplaceMode.AIR
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, this.height - 2, 0),
                this.girth,
                width - 0.5F,
                1,
                EnumReplaceMode.AIR
        );
    }

    /**
     * Attempts to spawn fruit blocks around the trunk.
     */
    @Override
    protected void generateExtras(
            final Level level,
            final RandomSource random,
            final BlockPos startPos
    ) {
        if (!this.treeGen.allowsFruitBlocks()) {
            return;
        }

        for (int y = this.minPodHeight; y < this.height; y++) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos podPos = startPos
                        .relative(direction)
                        .above(y);

                if (level.isEmptyBlock(podPos)) {
                    this.treeGen.trySpawnFruitBlock(
                            level,
                            random,
                            podPos
                    );
                }
            }
        }
    }

    /**
     * Generates optional support stems around the tree.
     */
    protected void generateSupportStems(
            final Level level,
            final RandomSource random,
            final TreeBlockTypeLog wood,
            final BlockPos startPos,
            final int height,
            final int girth,
            final float chance,
            final float maxHeight
    ) {
        WorldGenHelper.generateSupportStems(
                wood,
                level,
                random,
                startPos,
                height,
                girth,
                chance,
                maxHeight
        );
    }

    /**
     * Small helper for subclasses that need a random height value.
     */
    protected int getRandomStemHeight(
            final RandomSource random,
            final int height,
            final float maxHeight
    ) {
        return random.nextInt(Math.max(1, Math.round(height * maxHeight)));
    }

    /**
     * Small helper for subclasses that need to test a random chance.
     */
    protected boolean rollChance(
            final RandomSource random,
            final float chance
    ) {
        return random.nextFloat() < chance;
    }
}
