package dragonshoard.arboretum.api.core;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

/**
 * Many things Forestry uses biome temperature and humidity to determine
 * whether they can work or spawn at a given location, and how they behave.
 * <p>
 * This enum concerns temperature.
 */
public enum EnumTemperature {
	NONE("None", "habitats/ocean", 0x808080),
	ICY("Icy", "habitats/snow", 0xaafff0),
	COLD("Cold", "habitats/taiga", 0x72ddf7),
	NORMAL("Normal", "habitats/plains", 0xffd013),
	WARM("Warm", "habitats/jungle", 0xfb8a24),
	HOT("Hot", "habitats/desert", 0xd61439),
	HELLISH("Hellish", "habitats/nether", 0x81032d);

	public static final EnumTemperature[] VALUES = values();

	public final String name;
	public final String iconIndex;
	public final int color;

	EnumTemperature(String name, String iconIndex, int color) {
		this.name = name;
		this.iconIndex = iconIndex;
		this.color = color;
	}

	public String getName() {
		return this.name;
	}

	public TextureAtlasSprite getSprite() {
		return ForestryAPI.textureManager.getDefault(iconIndex);
	}

	/**
	 * Determines the EnumTemperature from a floating-point representation of
	 * Minecraft biome temperature. Hellish biomes are handled separately by
	 * {@link BiomeHelper#isBiomeHellish}.
	 *
	 * @param rawTemp raw temperature value
	 * @return EnumTemperature corresponding to the value of rawTemp
	 */
	public static EnumTemperature getFromValue(float rawTemp) {
		if (rawTemp > 1.00f) {
			return HOT;
		} else if (rawTemp > 0.85f) {
			return WARM;
		} else if (rawTemp > 0.35f) {
			return NORMAL;
		} else if (rawTemp > 0.0f) {
			return COLD;
		} else {
			return ICY;
		}
	}

	public static EnumTemperature getFromBiome(Biome biome) {
		return getFromValue(biome.getBaseTemperature());
	}

	/**
	 * @deprecated Use {@link #getFromBiome(Biome, BlockPos)} instead.
	 */
	@Deprecated
	public static EnumTemperature getFromBiome(Biome biome, Level level, BlockPos pos) {
		return getFromBiome(biome, pos);
	}

	public static EnumTemperature getFromBiome(Biome biome, BlockPos pos) {
		return getFromValue(biome.getBaseTemperature());
	}
}