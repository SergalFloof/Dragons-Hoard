package dragonshoard.binnie.extratrees.worldgen;

import dragonshoard.forestry.api.world.ITreeGenData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.Random;

public interface WorldGenBlockType {
	void setBlock(final Level level, final ITreeGenData tree, final BlockPos pos, Random random);
}
