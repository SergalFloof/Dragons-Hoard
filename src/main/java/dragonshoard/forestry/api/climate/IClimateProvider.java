package dragonshoard.forestry.api.climate;

import net.minecraft.world.level.biome.Biome;

import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;

/**
 * Provides information about the climate on a specific position or of a tile entity.
 */
public interface IClimateProvider {
	Biome getBiome();

	EnumTemperature getTemperature();

	EnumHumidity getHumidity();
}