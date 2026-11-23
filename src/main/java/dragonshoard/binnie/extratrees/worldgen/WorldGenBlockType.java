
package dragonshoard.binnie.extratrees.worldgen;

import dragonshoard.forestry.api.world.ITreeGenData;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public interface WorldGenBlockType {

    void setBlock(
            Level world,
            ITreeGenData tree,
            BlockPos pos,
            RandomSource random
    );
}
