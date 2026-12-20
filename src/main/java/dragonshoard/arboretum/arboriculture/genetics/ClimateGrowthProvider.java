
package dragonshoard.arboretum.arboriculture.genetics;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.IGrowthProvider;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.EnumTolerance;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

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
