package dragonshoard.forestry.core.genetics.mutations;



import dragonshoard.forestry.api.climate.IClimateProvider;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IGenome;
import dragonshoard.forestry.api.genetics.IMutationCondition;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class MutationConditionTemperature implements IMutationCondition {

	private final EnumTemperature minTemperature;
	private final EnumTemperature maxTemperature;

	public MutationConditionTemperature(EnumTemperature minTemperature, EnumTemperature maxTemperature) {
		this.minTemperature = minTemperature;
		this.maxTemperature = maxTemperature;
	}

	@Override
	public float getChance(Level world, BlockPos pos, IAllele allele0, IAllele allele1, IGenome genome0, IGenome genome1, IClimateProvider climate) {
		EnumTemperature biomeTemperature = climate.getTemperature();

		if (biomeTemperature.ordinal() < minTemperature.ordinal() || biomeTemperature.ordinal() > maxTemperature.ordinal()) {
			return 0;
		}
		return 1;
	}

	@Override
	public String getDescription() {
		String minString = AlleleManager.climateHelper.toDisplay(minTemperature);

		if (minTemperature != maxTemperature) {
			String maxString = AlleleManager.climateHelper.toDisplay(maxTemperature);
			return Translator.translateToLocal("for.mutation.condition.temperature.range").replace("%LOW", minString).replace("%HIGH", maxString);
		} else {
			return Translator.translateToLocalFormatted("for.mutation.condition.temperature.single", minString);
		}
	}
}
