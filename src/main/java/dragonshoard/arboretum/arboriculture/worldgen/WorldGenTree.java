
package dragonshoard.arboretum.arboriculture.worldgen;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.ITreeModifier;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public abstract class WorldGenTree extends WorldGenArboriculture {

    private static final int minHeight = 4;
    private static final int maxHeight = 80;

    private final int baseHeight;
    private final int heightVariation;

    protected int girth;
    protected int height;

    protected WorldGenTree(
            ITreeGenData tree,
            int baseHeight,
            int heightVariation) {
        super(tree);
        this.baseHeight = baseHeight;
        this.heightVariation = heightVariation;
    }

    @Override
    public Set<BlockPos> generateTrunk(
            Level level,
            RandomSource random,
            TreeBlockTypeLog wood,
            BlockPos startPos) {

        WorldGenHelper.generateTreeTrunk(
                level,
                random,
                wood,
                startPos,
                height,
                girth,
                0,
                0,
                null,
                0
        );

        return Collections.emptySet();
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos) {

        int leafHeight = height + 1;

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafHeight--, 0),
                girth,
                girth,
                1,
                WorldGenHelper.EnumReplaceMode.AIR
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafHeight--, 0),
                girth,
                0.5f + girth,
                1,
                WorldGenHelper.EnumReplaceMode.AIR
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafHeight--, 0),
                girth,
                1.9f + girth,
                1,
                WorldGenHelper.EnumReplaceMode.AIR
        );

        WorldGenHelper.generateCylinderFromTreeStartPos(
                level,
                leaf,
                startPos.offset(0, leafHeight, 0),
                girth,
                1.9f + girth,
                1,
                WorldGenHelper.EnumReplaceMode.AIR
        );
    }

    @Override
    protected void generateExtras(
            Level level,
            RandomSource random,
            BlockPos startPos) {

        if (hasPods()) {
            WorldGenHelper.generatePods(
                    tree,
                    level,
                    random,
                    startPos,
                    height,
                    minPodHeight,
                    girth,
                    WorldGenHelper.EnumReplaceMode.AIR
            );
        }
    }

    @Override
    @Nullable
    public BlockPos getValidGrowthPos(Level level, BlockPos pos) {
        return tree.canGrow(level, pos, girth, height);
    }

    @Override
    public final void preGenerate(
            Level level,
            RandomSource random,
            BlockPos startPos) {

        super.preGenerate(level, random, startPos);

        height = determineHeight(
                level,
                random,
                baseHeight,
                heightVariation
        );

        girth = tree.getGirth();
    }

    protected int modifyByHeight(
            Level level,
            int val,
            int min,
            int max) {

        ITreeModifier treeModifier =
                TreeManager.treeRoot.getTreekeepingMode(level);

        int determined = Math.round(
                val
                        * tree.getHeightModifier()
                        * treeModifier.getHeightModifier(
                                tree.getGenome(),
                                1f
                        )
        );

        return Math.max(min, Math.min(max, determined));
    }

    private int determineHeight(
            Level level,
            RandomSource random,
            int required,
            int variation) {

        ITreeModifier treeModifier =
                TreeManager.treeRoot.getTreekeepingMode(level);

        int baseHeight = required + random.nextInt(variation);

        int determined = Math.round(
                baseHeight
                        * tree.getHeightModifier()
                        * treeModifier.getHeightModifier(
                                tree.getGenome(),
                                1f
                        )
        );

        return Math.max(minHeight, Math.min(maxHeight, determined));
    }
}
