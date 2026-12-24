package dragonshoard.api.tiles;

import dragonshoard.api.core.CapabilitiesHelper;

import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

public final class TilesAPI {

    public static final net.minecraftforge.common.capabilities.Capability<IControllable> CAP_CONTROLLABLE =
            CapabilityManager.get(new CapabilityToken<>() {});

    public static final net.minecraftforge.common.capabilities.Capability<IHasWork> CAP_HAS_WORK =
            CapabilityManager.get(new CapabilityToken<>() {});

    public static final net.minecraftforge.common.capabilities.Capability<IHeatable> CAP_HEATABLE =
            CapabilityManager.get(new CapabilityToken<>() {});

    public static final net.minecraftforge.common.capabilities.Capability<ITileAreaProvider> CAP_TILE_AREA_PROVIDER =
            CapabilityManager.get(new CapabilityToken<>() {});

    private TilesAPI() {
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        CapabilitiesHelper.registerCapability(event, IControllable.class);
        CapabilitiesHelper.registerCapability(event, IHasWork.class);
        CapabilitiesHelper.registerCapability(event, IHeatable.class);
        CapabilitiesHelper.registerCapability(event, ITileAreaProvider.class);
    }
}