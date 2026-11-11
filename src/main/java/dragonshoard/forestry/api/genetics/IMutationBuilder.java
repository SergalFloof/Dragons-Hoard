package dragonshoard.forestry.api.genetics;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;

/**
 * Set custom mutation requirements.
 */
public interface IMutationBuilder {

	IMutation build();

	IMutationBuilder setIsSecret();

	IMutationBuilder restrictTemperature(EnumTemperature temperature);

	IMutationBuilder restrictTemperature(EnumTemperature minTemperature, EnumTemperature maxTemperature);

	IMutationBuilder restrictHumidity(EnumHumidity humidity);

	IMutationBuilder restrictHumidity(EnumHumidity minHumidity, EnumHumidity maxHumidity);

	/**
	 * Restrict this mutation to biomes matching any of the specified biome tags.
	 */
	IMutationBuilder restrictBiomeType(TagKey<Biome>... biomeTags);

	IMutationBuilder restrictDateRange(int startMonth, int startDay, int endMonth, int endDay);

	IMutationBuilder requireDay();

	IMutationBuilder requireNight();

	IMutationBuilder requireResource(BlockState... acceptedBlockStates);

	/**
	 * @deprecated Ore dictionary names are no longer supported by modern Minecraft.
	 * Use a block tag-based resource requirement instead.
	 */
	@Deprecated
	IMutationBuilder requireResource(String oreDictName);

	IMutationBuilder addMutationCondition(IMutationCondition mutationCondition);
}