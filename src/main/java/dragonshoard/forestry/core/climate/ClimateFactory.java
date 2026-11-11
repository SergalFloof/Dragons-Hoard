package dragonshoard.forestry.core.climate;

import dragonshoard.forestry.api.climate.IClimateFactory;
import dragonshoard.forestry.api.climate.IClimateHousing;
import dragonshoard.forestry.api.climate.IClimateListener;
import dragonshoard.forestry.api.climate.IClimateTransformer;
import dragonshoard.forestry.api.core.ILocatable;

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
