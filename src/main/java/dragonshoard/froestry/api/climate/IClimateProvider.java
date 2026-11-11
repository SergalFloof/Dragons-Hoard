package forestry.api.climate;

import net.minecraft.world.level.biome.Biome;

import forestry.api.core.EnumHumidity;
import forestry.api.core.EnumTemperature;

/**
 * Provides information about the climate on a specific position or of a tile entity.
 */
public interface IClimateProvider {
	Biome getBiome();

	EnumTemperature getTemperature();

	EnumHumidity getHumidity();
}