
package dragonshoard.forestry.core.fluids;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidStack;

import dragonshoard.forestry.registration.FluidRegistration;

public class ManagerLiquid {

    public static final String WATER = "water";
    public static final String CREOSOTE = "fluid.creosote";

    private final Map<String, FluidType> fluidDefinitions =
            new LinkedHashMap<>();

    private final Map<String, BinnieFluid> registeredFluids =
            new LinkedHashMap<>();

    /*
     * Registers Binnie fluid definitions through Forestry's central
     * fluid registration system.
     */
    public void createLiquids(IFluidDefinition[] definitions) {

        for (IFluidDefinition definition : definitions) {

            if (definition == null) {
                continue;
            }

            FluidType type = definition.getType();

            if (type == null) {
                continue;
            }

            String identifier =
                    type.getIdentifier().toLowerCase(Locale.ROOT);

            if (registeredFluids.containsKey(identifier)) {
                continue;
            }

            BinnieFluid fluid =
                    FluidRegistration.registerBinnieFluid(type);

            fluidDefinitions.put(identifier, type);
            registeredFluids.put(identifier, fluid);
        }
    }

    @Nullable
    public BinnieFluid getBinnieFluid(String name) {

        if (name == null) {
            return null;
        }

        return registeredFluids.get(
                name.toLowerCase(Locale.ROOT)
        );
    }

    @Nullable
    public FluidStack getFluidStack(String name, int amount) {

        BinnieFluid fluid = getBinnieFluid(name);

        if (fluid == null) {
            return null;
        }

        return new FluidStack(fluid.getFluid(), amount);
    }

    @Nullable
    public FluidStack getFluidStack(String name) {

        return getFluidStack(
                name,
                IFluidDefinition.BUCKET_VOLUME
        );
    }

    public Map<String, FluidType> getFluids() {
        return Map.copyOf(fluidDefinitions);
    }

    /*
     * Kept for compatibility with older initialization calls.
     * Fluid registries are now attached by Forestry.
     */
    public void register(IEventBus modEventBus) {
    }

    public void init() {
    }

    public void postInit() {
        // Binnie container conversion recipes still need to be migrated.
    }
}
