
package dragonshoard.binnie.extratrees.worldgen;

import dragonshoard.forestry.api.world.ITreeGenData;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class BlockTypeVoid implements WorldGenBlockType {

    @Override
    public void setBlock(
            Level world,
            ITreeGenData tree,
            BlockPos pos,
            RandomSource random
    ) {
        world.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);

        if (world.getBlockEntity(pos) != null) {
            world.removeBlockEntity(pos);
        }
    }
}
