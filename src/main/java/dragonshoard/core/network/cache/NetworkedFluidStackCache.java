package dragonshoard.core.network.cache;

import java.io.IOException;
import java.util.Objects;

import dragonshoard.core.network.PacketBufferBC;
import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

public class NetworkedFluidStackCache
        extends NetworkedObjectCache<FluidStack> {

    private static final int FLUID_AMOUNT = 1;

    public NetworkedFluidStackCache() {
        super(new FluidStack(
                net.minecraft.world.level.material.Fluids.WATER,
                FLUID_AMOUNT
        ));
    }

    @Override
    protected Object2IntMap<FluidStack> createObject2IntMap() {
        return new Object2IntOpenCustomHashMap<>(
                new Hash.Strategy<FluidStack>() {

                    @Override
                    public int hashCode(FluidStack stack) {
                        if (stack == null || stack.isEmpty()) {
                            return 0;
                        }

                        return Objects.hash(
                                stack.getFluid(),
                                stack.getTag()
                        );
                    }

                    @Override
                    public boolean equals(
                            FluidStack first,
                            FluidStack second
                    ) {
                        if (first == null || second == null) {
                            return first == second;
                        }

                        if (first.isEmpty() || second.isEmpty()) {
                            return first.isEmpty() && second.isEmpty();
                        }

                        return first.getFluid() == second.getFluid()
                                && Objects.equals(
                                        first.getTag(),
                                        second.getTag()
                                );
                    }
                }
        );
    }

    @Override
    protected FluidStack copyOf(FluidStack object) {
        if (object == null || object.isEmpty()) {
            return FluidStack.EMPTY;
        }

        FluidStack copy = object.copy();
        copy.setAmount(FLUID_AMOUNT);
        return copy;
    }

    @Override
    protected void writeObject(
            FluidStack object,
            PacketBufferBC buffer
    ) {
        if (object == null || object.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot serialize an empty fluid cache entry"
            );
        }

        ResourceLocation fluidId =
                ForgeRegistries.FLUIDS.getKey(object.getFluid());

        if (fluidId == null) {
            throw new IllegalStateException(
                    "Fluid is not registered: " + object.getFluid()
            );
        }

        buffer.writeResourceLocation(fluidId);

        CompoundTag tag = object.getTag();
        buffer.writeNbt(tag);
    }

    @Override
    protected FluidStack readObject(PacketBufferBC buffer)
            throws IOException {
        ResourceLocation fluidId = buffer.readResourceLocation();

        var fluid = ForgeRegistries.FLUIDS.getValue(fluidId);

        if (fluid == null) {
            throw new IOException(
                    "Unknown fluid in object cache: " + fluidId
            );
        }

        CompoundTag tag = buffer.readNbt();

        return new FluidStack(fluid, FLUID_AMOUNT, tag);
    }

    @Override
    protected String getCacheName() {
        return "FluidStack";
    }
}