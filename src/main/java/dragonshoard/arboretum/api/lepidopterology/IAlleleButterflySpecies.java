package dragonshoard.arboretum.api.lepidopterology;

import java.util.Map;
import java.util.Set;

import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;

public interface IAlleleButterflySpecies extends IAlleleSpecies {

	/**
	 * @return The IButterflyRoot.
	 */
	@Override
	IButterflyRoot getRoot();

	/**
	 * @return Path of the texture to use for entity rendering.
	 */
	String getEntityTexture();

	/**
	 * @return Path of the texture to use for the item model.
	 */
	String getItemTexture();

	/**
	 * @return Biome tags in which this butterfly species can spawn.
	 */
	Set<TagKey<Biome>> getSpawnBiomes();

	/**
	 * @return True if a prospective spawn biome must not match a biome tag
	 * outside of {@link #getSpawnBiomes()}.
	 */
	boolean strictSpawnMatch();

	/**
	 * @return A value between 0 and 1 representing the rarity of the species,
	 * which affects its spawn rate.
	 */
	float getRarity();

	/**
	 * @return The distance below which this butterfly takes flight when it
	 * detects a player who is not sneaking.
	 */
	float getFlightDistance();

	/**
	 * @return True if this species is only active at night.
	 */
	boolean isNocturnal();

	/**
	 * @return The loot that drops when a butterfly is killed.
	 */
	Map<ItemStack, Float> getButterflyLoot();

	/**
	 * @return The loot that drops when a leaf containing a caterpillar is destroyed.
	 */
	Map<ItemStack, Float> getCaterpillarLoot();

	/**
	 * Registers this species' client-side sprites.
	 */
	void registerSprites();
}