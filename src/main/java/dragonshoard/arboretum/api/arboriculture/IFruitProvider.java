package dragonshoard.arboretum.api.arboriculture;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.IFruitFamily;

import java.util.Map;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

/**
 * Provides all information that is needed to spawn a fruit leaves / pod block in the world.
 */
public interface IFruitProvider {
	/**
	 * @return The fruit family of this fruit.
	 */
	IFruitFamily getFamily();

	/**
	 * Returns the color of the fruit sprite based on the ripening time of the fruit.
	 *
	 * @param genome       The genome of the tree of the pod / leaves block.
	 * @param ripeningTime The ripening time of the leaves / pod block. From 0 to {@link #getRipeningPeriod()}.
	 */
	int getColour(ITreeGenome genome, BlockGetter world, BlockPos pos, int ripeningTime);

	/**
	 * Return the color to use for decorative leaves. Usually the ripe color.
	 */
	int getDecorativeColor();

	/**
	 * Determines if fruit block of this provider is considered a leaf block.
	 *
	 * @param genome The genome of the tree of the pod / leaves block.
	 * @param world  The level in which the pod / leaves block is located.
	 * @param pos    The position of the pod / leaves block.
	 * @return True if this provider provides a fruit leaf for the given genome at the given position.
	 */
	boolean isFruitLeaf(ITreeGenome genome, Level world, BlockPos pos);

	/**
	 * The chance that these leaves contain fruits or that a pod block spawns.
	 *
	 * @param genome The genome of the tree of the pod / leaves block.
	 * @return The chance that these leaves contain fruits or that a pod block spawns.
	 */
	default float getFruitChance(ITreeGenome genome, Level world, BlockPos pos) {
		ITreeRoot treeRoot = TreeManager.treeRoot;
		if (treeRoot == null) {
			return 0.0F;
		}
		float yieldModifier = treeRoot.getTreekeepingMode(world).getYieldModifier(genome, 1.0F);
		return genome.getYield() * yieldModifier * 2.5F;
	}

	/**
	 * @return How many successful ripening block ticks a fruit needs to be ripe.
	 */
	int getRipeningPeriod();

	/**
	 * A map that contains all products and their associated drop chances.
	 *
	 * @return A map of products and their associated drop chances.
	 */
	Map<ItemStack, Float> getProducts();

	/**
	 * A map that contains all specialties and their associated drop chances.
	 *
	 * @return A map of specialties and their associated drop chances.
	 */
	Map<ItemStack, Float> getSpecialty();

	/**
	 * Returns all drops of this block if you harvest it.
	 *
	 * @param genome       The genome of the tree of the leaves / pod.
	 * @param ripeningTime The ripening time of the block. From 0 to {@link #getRipeningPeriod()}.
	 */
	NonNullList<ItemStack> getFruits(ITreeGenome genome, Level world, BlockPos pos, int ripeningTime);

	/**
	 * @return Short, human-readable identifier used in the treealyzer.
	 */
	String getDescription();

	/**
	 * @return The location of the pod model in the "modid:pods/" folder.
	 */
	@Nullable
	String getModelName();

	/**
	 * @return The mod ID that adds this fruit provider. Needed for the allele of this fruit.
	 */
	String getModID();

	/* TEXTURE OVERLAY */

	/**
	 * @param ripeningTime Elapsed ripening time for the fruit.
	 * @return ResourceLocation of the texture to overlay on the leaf block.
	 */
	@Nullable
	ResourceLocation getSprite(ITreeGenome genome, BlockGetter world, BlockPos pos, int ripeningTime);

	/**
	 * Return the ResourceLocation to display on decorative leaves.
	 */
	@Nullable
	ResourceLocation getDecorativeSprite();

	/**
	 * @return true if this fruit provider requires fruit blocks to spawn, false otherwise.
	 */
	boolean requiresFruitBlocks();

	/**
	 * Tries to spawn a fruit block at the potential position when the tree generates.
	 * Spawning a fruit has a random chance of success based on {@link ITreeGenome#getSappiness()}.
	 *
	 * @return true if a fruit block was spawned, false otherwise.
	 */
	boolean trySpawnFruitBlock(ITreeGenome genome, Level world, Random rand, BlockPos pos);

	/**
	 * Can be used to register the sprites that can be returned with
	 * {@link #getSprite(ITreeGenome, BlockGetter, BlockPos, int)}.
	 */
	void registerSprites();
}