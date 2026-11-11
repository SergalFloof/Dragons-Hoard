package dragonshoard.forestry.api.arboriculture;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

import dragonshoard.forestry.api.core.IArmorNaturalist;

public class ArboricultureCapabilities {
	/**
	 * Capability for {@link IArmorNaturalist}.
	 * The default instance will always show pollination with no side effects.
	 */
	public static final Capability<IArmorNaturalist> ARMOR_NATURALIST =
			CapabilityManager.get(new CapabilityToken<>() {});
}