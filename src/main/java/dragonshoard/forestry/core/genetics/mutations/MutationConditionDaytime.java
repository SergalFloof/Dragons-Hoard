package dragonshoard.forestry.core.genetics.mutations;



import dragonshoard.forestry.api.climate.IClimateProvider;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IGenome;
import dragonshoard.forestry.api.genetics.IMutationCondition;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class MutationConditionDaytime implements IMutationCondition {

	private final boolean daytime;

	public MutationConditionDaytime(boolean daytime) {
		this.daytime = daytime;
	}

	@Override
	public float getChance(Level world, BlockPos pos, IAllele allele0, IAllele allele1, IGenome genome0, IGenome genome1, IClimateProvider climate) {
		if (world.isDay() == daytime) {
			return 1;
		}
		return 0;
	}

	@Override
	public String getDescription() {
		if (daytime) {
			return Translator.translateToLocal("for.mutation.condition.daytime.day");
		} else {
			return Translator.translateToLocal("for.mutation.condition.daytime.night");
		}
	}
}
