package dragonshoard.arboretum.api.world;

import javax.annotation.Nullable;


import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.arboriculture.ITreeGenome;

public interface ITreeGenData {

	int getGirth();

	float getHeightModifier();

	/**
	 * @return Position that this tree can grow. May be different from pos if there are multiple saplings.
	 * Returns null if a sapling at the given position cannot grow into a tree.
	 */
	@Nullable
	BlockPos canGrow(Level level, BlockPos pos, int expectedGirth, int expectedHeight);

	@Deprecated
	boolean setLeaves(Level level, @Nullable GameProfile owner, BlockPos pos);

	default boolean setLeaves(Level level, @Nullable GameProfile owner, BlockPos pos, RandomSource random) {
		return setLeaves(level, owner, pos);
	}

	boolean setLogBlock(Level level, BlockPos pos, Direction direction);

	boolean allowsFruitBlocks();

	boolean trySpawnFruitBlock(Level level, RandomSource rand, BlockPos pos);

	ITreeGenome getGenome();
}