package dragonshoard.forestry.api.apiculture;



import dragonshoard.forestry.api.genetics.EnumTolerance;
import dragonshoard.forestry.api.genetics.IFlowerProvider;
import dragonshoard.forestry.api.genetics.IGenome;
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
