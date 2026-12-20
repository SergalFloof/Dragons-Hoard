
package dragonshoard.arboretum.arboriculture.tiles;

import java.util.Random;

import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.ITreekeepingMode;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.arboriculture.worldgen.WorldGenArboriculture;
import dragonshoard.arboretum.core.worldgen.WorldGenBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

public class TileSapling extends TileTreeContainer {

    private int timesTicked;

    public TileSapling(
            net.minecraft.world.level.block.entity.BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    /* SAVING & LOADING */

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("TT", timesTicked);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        timesTicked = tag.getInt("TT");
    }

    /* UPDATING */

    @Override
    public void onBlockTick(
            Level level,
            BlockPos pos,
            BlockState state,
            Random random
    ) {
        timesTicked++;
        tryGrow(random, false);
    }

    private static int getRequiredMaturity(Level level, ITree tree) {
        ITreekeepingMode treekeepingMode =
                TreeManager.treeRoot.getTreekeepingMode(level);

        float maturationModifier =
                treekeepingMode.getMaturationModifier(
                        tree.getGenome(),
                        1.0F
                );

        return Math.round(
                tree.getRequiredMaturity() * maturationModifier
        );
    }

    /* BONEMEAL */

    public boolean canAcceptBoneMeal(Random random) {
        ITree tree = getTree();

        if (tree == null || level == null) {
            return false;
        }

        int maturity = getRequiredMaturity(level, tree);

        if (timesTicked < maturity) {
            return true;
        }

        // Once mature, check whether the tree can grow at this position.
        return tree.canGrow(
                level,
                getBlockPos(),
                tree.getGirth(),
                tree.getGirth()
        ) != null;
    }

    /* GROWTH */

    public void tryGrow(Random random, boolean bonemealed) {
        ITree tree = getTree();

        if (tree == null || level == null || level.isClientSide) {
            return;
        }

        int maturity = getRequiredMaturity(level, tree);

        if (timesTicked < maturity) {
            if (!bonemealed) {
                return;
            }

            // Bonemeal completes the sapling's maturity and attempts growth now.
            timesTicked = maturity;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        WorldGenBase generator = tree.getTreeGenerator(
                level,
                getBlockPos(),
                bonemealed
        );

        RandomSource randomSource = RandomSource.create(random.nextLong());

        // Select the Level overload so WorldGenArboriculture's actual
        // implementation is invoked instead of WorldGenBase's fallback.
        boolean generated = generator.generate(
                (Level) serverLevel,
                randomSource,
                getBlockPos(),
                false
        );

        if (generated) {
            TreeManager.treeRoot.getBreedingTracker(
                    level,
                    getOwnerHandler().getOwner()
            ).registerBirth(tree);
        }
    }
}
