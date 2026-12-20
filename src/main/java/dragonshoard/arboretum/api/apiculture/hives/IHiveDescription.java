
package dragonshoard.arboretum.api.apiculture.hives;

import java.util.Random;

import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

public interface IHiveDescription {

    /**
     * The hive generator for this hive.
     */
    IHiveGen getHiveGen();

    /**
     * The hive block state to be placed in the world.
     */
    BlockState getBlockState();

    /**
     * Returns true if the hive can be generated in this biome.
     * Used as a fast early-elimination check for hives that are
     * unlikely to spawn in the area.
     */
    boolean isGoodBiome(Holder<Biome> biome);

    boolean isGoodHumidity(EnumHumidity humidity);

    boolean isGoodTemperature(EnumTemperature temperature);

    /**
     * Relative chance for a hive to generate in a chunk.
     * The default is 1.0. Higher values result in more hives,
     * while lower values result in fewer.
     *
     * Tree hives may use values around 3.0 to 4.0 because
     * fewer suitable generation locations are available.
     */
    float getGenChance();

    /**
     * Called after successful hive generation.
     *
     * @param level The level in which the hive was generated.
     * @param rand Random number generator.
     * @param pos Position of the new hive.
     */
    void postGen(Level level, Random rand, BlockPos pos);
}
