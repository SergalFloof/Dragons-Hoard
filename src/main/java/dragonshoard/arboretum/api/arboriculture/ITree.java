package dragonshoard.arboretum.api.arboriculture;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.feature.Feature;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.world.ITreeGenData;
import dragonshoard.arboretum.core.worldgen.WorldGenBase;

public interface ITree extends IIndividual, ITreeGenData {

	void mate(ITree other);

	IEffectData[] doEffect(IEffectData[] storedData, Level level, BlockPos pos);

	IEffectData[] doFX(IEffectData[] storedData, Level level, BlockPos pos);

	@Override
	ITreeGenome getGenome();

	@Nullable
	ITreeGenome getMate();

	/**
	 * @since Forestry 4.0
	 */
	List<ITree> getSaplings(Level level, @Nullable GameProfile playerProfile, BlockPos pos, float modifier);

	// Products, Chance
	Map<ItemStack, Float> getProducts();

	// Specialties, Chance
	Map<ItemStack, Float> getSpecialties();

	NonNullList<ItemStack> produceStacks(Level level, BlockPos pos, int ripeningTime);

	/**
	 * @return Boolean indicating whether a sapling can stay planted at the given position.
	 */
	boolean canStay(BlockGetter level, BlockPos pos);

	/**
	 * @return Position that this tree can grow. May be different from pos if there are multiple saplings.
	 * Returns null if a sapling at the given position cannot grow into a tree.
	 */
	@Override
	@Nullable
	BlockPos canGrow(Level level, BlockPos pos, int expectedGirth, int expectedHeight);

	/**
	 * @return Integer denoting the maturity (block ticks) required for a sapling to attempt to grow into a tree.
	 */
	int getRequiredMaturity();

	/**
	 * @return Integer denoting how resilient leaf blocks are against adverse influences (i.e. caterpillars).
	 */
	int getResilience();

	/**
	 * @return Integer denoting the size of the tree trunk.
	 */
	@Override
	int getGirth();

	WorldGenBase getTreeGenerator(Level level, BlockPos pos, boolean wasBonemealed);

	@Override
	ITree copy();

	boolean isPureBred(EnumTreeChromosome chromosome);

	boolean canBearFruit();
}