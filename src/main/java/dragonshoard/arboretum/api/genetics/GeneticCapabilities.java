package dragonshoard.arboretum.api.genetics;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public class GeneticCapabilities {

	/**
	 * Capability for {@link IFilterLogic}.
	 */
	public static final Capability<IFilterLogic> FILTER_LOGIC =
			CapabilityManager.get(new CapabilityToken<>() {});
}