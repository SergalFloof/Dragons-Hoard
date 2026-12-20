package dragonshoard.arboretum.core.climate;

import dragonshoard.arboretum.api.climate.IClimateFactory;
import dragonshoard.arboretum.api.climate.IClimateHousing;
import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.api.climate.IClimateTransformer;
import dragonshoard.arboretum.api.core.ILocatable;

public class ClimateFactory implements IClimateFactory {
	public static final IClimateFactory INSTANCE = new ClimateFactory();

	private ClimateFactory() {
	}

	@Override
	public IClimateTransformer createTransformer(IClimateHousing housing) {
		return new ClimateTransformer(housing);
	}

	@Override
	public IClimateListener createListener(ILocatable locatable) {
		return new ClimateListener(locatable);
	}
}
