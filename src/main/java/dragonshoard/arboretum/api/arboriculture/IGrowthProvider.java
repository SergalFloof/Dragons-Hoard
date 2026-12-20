package dragonshoard.arboretum.api.arboriculture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public interface IGrowthProvider {

	boolean canSpawn(ITree tree, Level level, BlockPos pos);

	boolean isBiomeValid(ITree tree, Biome biome);
}