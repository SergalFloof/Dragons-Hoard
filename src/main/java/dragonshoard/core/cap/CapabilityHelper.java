package dragonshoard.core.cap;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import dragonshoard.api.core.EnumPipePart;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

public class CapabilityHelper implements ICapabilityProvider {

    private final Map<EnumPipePart, Map<Capability<?>, Supplier<?>>> caps =
            new EnumMap<>(EnumPipePart.class);

    private final List<ICapabilityProvider> additional = new ArrayList<>();

    public CapabilityHelper() {
        for (EnumPipePart face : EnumPipePart.VALUES) {
            caps.put(face, new HashMap<>());
        }
    }

    private Map<Capability<?>, Supplier<?>> getCapMap(@Nullable Direction facing) {
        return caps.get(EnumPipePart.fromFacing(facing));
    }

    public <T> void addCapabilityInstance(
            @Nullable Capability<T> cap,
            T instance,
            EnumPipePart... parts
    ) {
        Supplier<T> supplier = () -> instance;
        addCapability(cap, supplier, parts);
    }

    public <T> void addCapability(
            @Nullable Capability<T> cap,
            Supplier<T> getter,
            EnumPipePart... parts
    ) {
        if (cap == null) {
            return;
        }

        for (EnumPipePart part : parts) {
            caps.get(part).put(cap, getter);
        }
    }

    public <T> void addCapability(
            @Nullable Capability<T> cap,
            Function<Direction, T> getter,
            EnumPipePart... parts
    ) {
        if (cap == null) {
            return;
        }

        for (EnumPipePart part : parts) {
            caps.get(part).put(cap, () -> getter.apply(part.face));
        }
    }

    public <T extends ICapabilityProvider> T addProvider(T provider) {
        if (provider != null) {
            additional.add(provider);
        }
        return provider;
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction facing
    ) {
        Map<Capability<?>, Supplier<?>> capMap = getCapMap(facing);
        Supplier<?> supplier = capMap.get(capability);

        if (supplier != null) {
            @SuppressWarnings("unchecked")
            T instance = (T) supplier.get();
            return LazyOptional.of(() -> instance);
        }

        for (ICapabilityProvider provider : additional) {
            LazyOptional<T> optional = provider.getCapability(capability, facing);
            if (optional.isPresent()) {
                return optional;
            }
        }

        return LazyOptional.empty();
    }
}