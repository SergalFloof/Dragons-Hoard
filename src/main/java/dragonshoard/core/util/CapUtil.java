
package dragonshoard.core.util;

import dragonshoard.api.inventory.IItemTransactor;

import javax.annotation.Nullable;

import net.minecraft.core.Direction;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

public final class CapUtil {

    public static final Capability<net.minecraftforge.items.IItemHandler> CAP_ITEMS =
            ForgeCapabilities.ITEM_HANDLER;

    public static final Capability<net.minecraftforge.fluids.capability.IFluidHandler> CAP_FLUIDS =
            ForgeCapabilities.FLUID_HANDLER;

    public static final Capability<IItemTransactor> CAP_ITEM_TRANSACTOR =
            CapabilityManager.get(new CapabilityToken<>() {});

    private CapUtil() {
    }

    @Nullable
    public static <T> T getCapability(
            @Nullable ICapabilityProvider provider,
            @Nullable Capability<T> capability,
            @Nullable Direction direction
    ) {
        if (provider == null || capability == null) {
            return null;
        }

        LazyOptional<T> optional = provider.getCapability(capability, direction);
        return optional.resolve().orElse(null);
    }
}
