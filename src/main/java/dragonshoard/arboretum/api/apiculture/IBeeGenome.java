package dragonshoard.arboretum.api.apiculture;



import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IFlowerProvider;
import dragonshoard.arboretum.api.genetics.IGenome;
import net.minecraft.core.Vec3i;

/**
 * Only the default implementation is supported.
 */
public interface IBeeGenome extends IGenome {

	@Override
	IAlleleBeeSpecies getPrimary();

	@Override
	IAlleleBeeSpecies getSecondary();

	float getSpeed();

	int getLifespan();

	int getFertility();

	EnumTolerance getToleranceTemp();

	EnumTolerance getToleranceHumid();

	boolean getNeverSleeps();

	boolean getToleratesRain();

	boolean getCaveDwelling();

	IFlowerProvider getFlowerProvider();

	int getFlowering();

	Vec3i getTerritory();

	IAlleleBeeEffect getEffect();

}
