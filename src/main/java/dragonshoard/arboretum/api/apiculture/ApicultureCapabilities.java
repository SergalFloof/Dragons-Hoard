
package dragonshoard.arboretum.api.apiculture;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public class ApicultureCapabilities {

    /**
     * Capability for {@link IArmorApiarist}.
     *
     * The default instance should protect the wearer without side effects.
     */
    public static final Capability<IArmorApiarist> ARMOR_APIARIST =
            CapabilityManager.get(new CapabilityToken<>() {});
}
