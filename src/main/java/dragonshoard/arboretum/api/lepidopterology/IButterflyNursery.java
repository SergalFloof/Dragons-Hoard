package dragonshoard.arboretum.api.lepidopterology;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.climate.IClimateProvider;
import dragonshoard.arboretum.api.genetics.IHousing;
import dragonshoard.arboretum.api.genetics.IIndividual;
import net.minecraft.world.level.Level;

public interface IButterflyNursery extends IHousing, IClimateProvider {
	@Nullable
	IButterfly getCaterpillar();

	@Nullable
	IIndividual getNanny();

	void setCaterpillar(@Nullable IButterfly caterpillar);

	boolean canNurse(IButterfly caterpillar);

	Level getWorldObj();

}
