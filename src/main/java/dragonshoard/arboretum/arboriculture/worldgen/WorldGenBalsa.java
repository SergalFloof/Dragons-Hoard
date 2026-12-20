
package dragonshoard.arboretum.arboriculture.worldgen;

import java.util.List;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class WorldGenBalsa extends WorldGenTree {

    public WorldGenBalsa(ITreeGenData tree) {
        super(tree, 6, 6);
    }

    @Override
    protected void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos) {

        BlockPos topPos = startPos.offset(0, height + 1, 0);
        BlockPos.MutableBlockPos leafCenter =
                new BlockPos.MutableBlockPos(
                        topPos.getX(),
                        topPos.getY(),
                        topPos.getZ()
                );
        float leafRadius = (girth - 1.0f) / 2.0f;

        WorldGenHelper.addBlock(
                level,
                leafCenter,
                leaf,
                WorldGenHelper.EnumReplaceMode.AIR
        );

        leafCenter.move(Direction.DOWN);

        WorldGenHelper.generateCylinderFromPos(
                level,
                leaf,
                leafCenter,
                leafRadius + girth,
                1,
                WorldGenHelper.EnumReplaceMode.SOFT
        );

        leafCenter.move(Direction.DOWN);

        if (height > 10) {
            WorldGenHelper.generateCylinderFromPos(
                    level,
                    leaf,
                    leafCenter,
                    leafRadius + girth,
                    1,
                    WorldGenHelper.EnumReplaceMode.SOFT
            );

            leafCenter.move(Direction.DOWN);
        }

        while (leafCenter.getY() > topPos.getY() - 6) {
            WorldGenHelper.generateCylinderFromPos(
                    level,
                    leaf,
                    leafCenter,
                    leafRadius + girth,
                    1,
                    WorldGenHelper.EnumReplaceMode.SOFT
            );

            leafCenter.move(Direction.DOWN);
        }
    }
}
