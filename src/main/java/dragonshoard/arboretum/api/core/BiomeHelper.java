package dragonshoard.arboretum.api.core;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

import net.minecraftforge.common.Tags;

public class BiomeHelper {

	private static final Map<ResourceKey<Biome>, Boolean> IS_BIOME_HELLISH_CACHE = new HashMap<>();

	/**
	 * Determines whether a biome has a hellish climate.
	 * Nether biomes are identified using their biome tags.
	 *
	 * @param biomeKey Resource key of the biome to check.
	 * @return {@code true} if the biome is considered Nether-type; {@code false} otherwise.
	 */
	public static boolean isBiomeHellish(ResourceKey<Biome> biomeKey) {
		return IS_BIOME_HELLISH_CACHE.computeIfAbsent(
				biomeKey,
				key -> key.equals(Biomes.NETHER_WASTES)
						|| key.equals(Biomes.SOUL_SAND_VALLEY)
						|| key.equals(Biomes.CRIMSON_FOREST)
						|| key.equals(Biomes.WARPED_FOREST)
						|| key.equals(Biomes.BASALT_DELTAS)
		);
	}
}