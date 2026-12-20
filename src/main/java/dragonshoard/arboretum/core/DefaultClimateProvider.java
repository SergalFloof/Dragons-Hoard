
package dragonshoard.arboretum.core;

import dragonshoard.arboretum.api.climate.IClimateProvider;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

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
