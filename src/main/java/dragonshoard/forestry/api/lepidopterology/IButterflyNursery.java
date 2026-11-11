package forestry.api.lepidopterology;

import javax.annotation.Nullable;

import net.minecraft.world.level.Level;

import forestry.api.climate.IClimateProvider;
import forestry.api.genetics.IHousing;
import forestry.api.genetics.IIndividual;

public interface IButterflyNursery extends IHousing, IClimateProvider {
	@Nullable
	IButterfly getCaterpillar();

	@Nullable
	IIndividual getNanny();

	void setCaterpillar(@Nullable IButterfly caterpillar);

	boolean canNurse(IButterfly caterpillar);

	Level getWorldObj();

}
