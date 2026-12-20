package dragonshoard.arboretum.api.climate;

import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import net.minecraft.world.level.biome.Biome;

/**
 * Provides information about the climate on a specific position or of a tile entity.
 */
public interface IClimateProvider {
	Biome getBiome();

	EnumTemperature getTemperature();

	EnumHumidity getHumidity();
}