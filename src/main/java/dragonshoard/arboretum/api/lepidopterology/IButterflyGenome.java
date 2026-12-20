package dragonshoard.arboretum.api.lepidopterology;

import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IFlowerProvider;
import dragonshoard.arboretum.api.genetics.IGenome;

public interface IButterflyGenome extends IGenome {

	@Override
	IAlleleButterflySpecies getPrimary();

	@Override
	IAlleleButterflySpecies getSecondary();

	float getSize();

	int getLifespan();

	int getMetabolism();

	int getFertility();

	float getSpeed();

	EnumTolerance getToleranceTemp();

	EnumTolerance getToleranceHumid();

	boolean getNocturnal();

	boolean getTolerantFlyer();

	boolean getFireResist();

	IFlowerProvider getFlowerProvider();

	IAlleleButterflyEffect getEffect();

	IAlleleButterflyCocoon getCocoon();

}
