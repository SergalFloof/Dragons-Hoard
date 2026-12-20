
package dragonshoard.arboretum.arboriculture.worldgen;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import com.mojang.authlib.GameProfile;

import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.ForgeEventFactory;
import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.arboriculture.tiles.TileSapling;
import dragonshoard.arboretum.arboriculture.tiles.TileTreeContainer;
import dragonshoard.arboretum.core.worldgen.WorldGenBase;
import dragonshoard.core.util.TopDownBlockPosComparator;
import dragonshoard.core.world.CoreBlockEntityUtil;

public abstract class WorldGenArboriculture extends WorldGenBase {

    protected static final int minPodHeight = 3;

    protected final ITreeGenData tree;

    protected WorldGenArboriculture(ITreeGenData tree) {
        this.tree = tree;
    }

    @Override
    public boolean generate(
            Level level,
            RandomSource random,
            BlockPos pos,
            boolean forced) {

        if (ForgeEventFactory.blockGrowFeature(
                level,
                random,
                pos,
                null
        ).getResult() == Event.Result.DENY) {
            return false;
        }

        GameProfile owner = getOwner(level, pos);

        TreeBlockTypeLeaf leaf = new TreeBlockTypeLeaf(tree, owner);
        TreeBlockTypeLog wood = new TreeBlockTypeLog(tree);

        preGenerate(level, random, pos);

        BlockPos genPos = forced
                ? pos
                : getValidGrowthPos(level, pos);

        if (genPos == null) {
            return false;
        }

        clearSaplings(level, genPos);

        List<BlockPos> branchEnds = new ArrayList<>(
                generateTrunk(level, random, wood, genPos)
        );

        branchEnds.sort(TopDownBlockPosComparator.INSTANCE);

        generateLeaves(level, random, leaf, branchEnds, genPos);
        generateExtras(level, random, genPos);

        return true;
    }

    @Nullable
    private static GameProfile getOwner(Level level, BlockPos pos) {
        TileTreeContainer tile = CoreBlockEntityUtil.getTile(
                level,
                pos,
                TileTreeContainer.class
        );

        return tile == null
                ? null
                : tile.getOwnerHandler().getOwner();
    }

    public void preGenerate(
            Level level,
            RandomSource random,
            BlockPos startPos) {
    }

    /**
     * Generate the tree's trunk.
     * Returns the positions of branch ends for leaf generation.
     */
    protected abstract Set<BlockPos> generateTrunk(
            Level level,
            RandomSource random,
            TreeBlockTypeLog wood,
            BlockPos startPos
    );

    protected abstract void generateLeaves(
            Level level,
            RandomSource random,
            TreeBlockTypeLeaf leaf,
            List<BlockPos> branchEnds,
            BlockPos startPos
    );

    protected abstract void generateExtras(
            Level level,
            RandomSource random,
            BlockPos startPos
    );

    @Nullable
    public abstract BlockPos getValidGrowthPos(
            Level level,
            BlockPos pos
    );

    public void clearSaplings(Level level, BlockPos genPos) {
        int treeGirth = tree.getGirth();

        for (int x = 0; x < treeGirth; x++) {
            for (int z = 0; z < treeGirth; z++) {
                BlockPos saplingPos = genPos.offset(x, 0, z);

                if (level.getBlockEntity(saplingPos) instanceof TileSapling) {
                    level.removeBlock(saplingPos, false);
                }
            }
        }
    }

    public boolean hasPods() {
        return tree.allowsFruitBlocks();
    }
}
