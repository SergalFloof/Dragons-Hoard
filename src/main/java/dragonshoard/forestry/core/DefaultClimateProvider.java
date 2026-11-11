
package dragonshoard.forestry.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import dragonshoard.forestry.api.climate.IClimateProvider;
import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;

public class DefaultClimateProvider implements IClimateProvider {

    private final Level level;
    private final BlockPos pos;

    public DefaultClimateProvider(Level level, BlockPos pos) {
        this.level = level;
        this.pos = pos;
    }

    @Override
    public Biome getBiome() {
        return level.getBiome(pos).value();
    }

    @Override
    public EnumTemperature getTemperature() {
        return EnumTemperature.getFromBiome(getBiome(), pos);
    }

    @Override
    public EnumHumidity getHumidity() {
        return EnumHumidity.getFromValue(
                getBiome().getModifiedClimateSettings().downfall()
        );
    }
}
