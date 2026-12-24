package dragonshoard.api.core;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

public final class CapabilitiesHelper {

    private CapabilitiesHelper() {
    }

    /**
     * Registers a capability type with Forge.
     *
     * Call this from a RegisterCapabilitiesEvent handler.
     */
    public static <T> void registerCapability(
            RegisterCapabilitiesEvent event,
            Class<T> clazz
    ) {
        event.register(clazz);
    }

    /**
     * @deprecated Capability registration is handled through
     *             RegisterCapabilitiesEvent.
     */
    @Deprecated
    public static <T> Capability<T> ensureRegistration(Capability<T> capability, Class<T> clazz) {
        if (capability == null) {
            throw new IllegalStateException(
                    "Capability registration failed for " + clazz.getName()
            );
        }

        return capability;
    }
}