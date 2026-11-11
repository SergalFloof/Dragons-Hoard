
package dragonshoard.forestry.arboriculture.genetics;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import dragonshoard.forestry.api.arboriculture.IGrowthProvider;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.EnumTolerance;

public class ClimateGrowthProvider implements IGrowthProvider {

    @Nullable
    private EnumTemperature temperature;

    @Nullable
    private EnumHumidity humidity;

    private final EnumTolerance temperatureTolerance;
    private final EnumTolerance humidityTolerance;

    public ClimateGrowthProvider(
            EnumTemperature temperature,
            EnumTolerance temperatureTolerance,
            EnumHumidity humidity,
            EnumTolerance humidityTolerance) {

        this.temperature = temperature;
        this.temperatureTolerance = temperatureTolerance;
        this.humidity = humidity;
        this.humidityTolerance = humidityTolerance;
    }

    public ClimateGrowthProvider() {
        this.temperature = null;
        this.temperatureTolerance = EnumTolerance.NONE;
        this.humidity = null;
        this.humidityTolerance = EnumTolerance.NONE;
    }

    @Override
    public boolean canSpawn(ITree tree, Level level, BlockPos pos) {
        return true;
    }

    @Override
    public boolean isBiomeValid(ITree tree, Biome biome) {
        EnumTemperature biomeTemperature =
                EnumTemperature.getFromBiome(biome);

        EnumHumidity biomeHumidity =
                EnumHumidity.getFromValue(
                        biome.getModifiedClimateSettings().downfall());

        ITreeGenome genome = tree.getGenome();

        if (temperature == null) {
            temperature = genome.getPrimary().getTemperature();
        }

        if (humidity == null) {
            humidity = genome.getPrimary().getHumidity();
        }

        return AlleleManager.climateHelper.isWithinLimits(
                biomeTemperature,
                biomeHumidity,
                temperature,
                temperatureTolerance,
                humidity,
                humidityTolerance
        );
    }
}
