package dragonshoard.arboretum.api.climate;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public class ClimateCapabilities {

	/**
	 * Capability for {@link IClimateListener}.
	 */
	public static final Capability<IClimateListener> CLIMATE_LISTENER =
			CapabilityManager.get(new CapabilityToken<>() {});

	/**
	 * Capability for {@link IClimateTransformer}.
	 */
	public static final Capability<IClimateTransformer> CLIMATE_TRANSFORMER =
			CapabilityManager.get(new CapabilityToken<>() {});
}