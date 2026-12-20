package dragonshoard.arboretum.apiculture.flowers;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import dragonshoard.arboretum.api.genetics.IFlowerGrowthHelper;
import dragonshoard.arboretum.api.genetics.IFlowerGrowthRule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

public class GrowthRuleFertilize implements IFlowerGrowthRule {

    private final List<Block> allowedBlocks;

    public GrowthRuleFertilize(Block... allowedBlocks) {
        this.allowedBlocks = Arrays.asList(allowedBlocks);
    }

    @Override
    @Deprecated
    public boolean growFlower(
            IFlowerGrowthHelper helper,
            String flowerType,
            Level level,
            BlockPos pos) {

        return growFlower(level, pos);
    }

    @Override
    public boolean growFlower(
            IFlowerGrowthHelper helper,
            String flowerType,
            Level level,
            BlockPos pos,
            Collection<BlockState> potentialFlowers) {

        return growFlower(level, pos);
    }

    private boolean growFlower(Level level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) {
            return false;
        }

        BlockState state = level.getBlockState(pos);
        Block ground = state.getBlock();

        for (Block allowedBlock : this.allowedBlocks) {
            if (allowedBlock == ground) {
                if (!state.hasProperty(CropBlock.AGE)) {
                    return false;
                }

                int age = state.getValue(CropBlock.AGE);

                if (age > 6) {
                    return false;
                }

                if (age < 6) {
                    age += level.random.nextInt(2) + 1;
                } else {
                    age = 7;
                }

                return level.setBlock(
                        pos,
                        state.setValue(CropBlock.AGE, age),
                        2);
            }
        }

        return false;
    }
}