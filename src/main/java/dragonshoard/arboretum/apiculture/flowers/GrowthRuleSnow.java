
package dragonshoard.arboretum.apiculture.flowers;

import java.util.Collection;

import dragonshoard.arboretum.api.genetics.IFlowerGrowthHelper;
import dragonshoard.arboretum.api.genetics.IFlowerGrowthRule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class GrowthRuleSnow implements IFlowerGrowthRule {

    @Override
    @Deprecated
    public boolean growFlower(
            IFlowerGrowthHelper helper,
            String flowerType,
            Level level,
            BlockPos pos
    ) {
        return isValidSpot(level, pos)
                && helper.plantRandomFlower(flowerType, level, pos);
    }

    @Override
    public boolean growFlower(
            IFlowerGrowthHelper helper,
            String flowerType,
            Level level,
            BlockPos pos,
            Collection<BlockState> potentialFlowers
    ) {
        return isValidSpot(level, pos)
                && helper.plantRandomFlower(
                        flowerType,
                        level,
                        pos,
                        potentialFlowers
                );
    }

    private boolean isValidSpot(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)
                || !level.getBlockState(pos).is(Blocks.SNOW)) {
            return false;
        }

        BlockState ground = level.getBlockState(pos.below());

        return ground.is(Blocks.DIRT)
                || ground.is(Blocks.GRASS_BLOCK);
    }
}
