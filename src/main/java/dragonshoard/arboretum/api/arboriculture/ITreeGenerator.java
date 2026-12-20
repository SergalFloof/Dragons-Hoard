package dragonshoard.arboretum.api.arboriculture;

import javax.annotation.Nullable;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenBase;

/**
 * Implements the tree generation for a tree species.
 */
public interface ITreeGenerator {

    WorldGenBase getWorldGenerator(ITreeGenData tree);;

	boolean setLogBlock(ITreeGenome genome, Level level, BlockPos pos, Direction direction);

	@Deprecated
	boolean setLeaves(ITreeGenome genome, Level level, @Nullable GameProfile owner, BlockPos pos);

	default boolean setLeaves(ITreeGenome genome, Level level, @Nullable GameProfile owner, BlockPos pos, Random rand) {
		return setLeaves(genome, level, owner, pos);
	}
}