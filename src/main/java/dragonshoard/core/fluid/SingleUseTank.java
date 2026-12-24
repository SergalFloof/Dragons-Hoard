
package dragonshoard.core.fluid;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;

public class SingleUseTank extends Tank {

    private static final String NBT_ACCEPTED_FLUID = "acceptedFluid";

    @Nullable
    private FluidStack acceptedFluid;

    public SingleUseTank(
            @Nonnull String name,
            int capacity,
            @Nullable BlockEntity tile
    ) {
        super(name, capacity, tile);
    }

    @Override
    public int fill(FluidStack resource, IFluidHandler.FluidAction action) {
        if (resource == null || resource.isEmpty()) {
            return 0;
        }

        if (acceptedFluid == null) {
            if (action.execute()) {
                acceptedFluid = resource.copy();
                acceptedFluid.setAmount(1);
            }
        } else if (!acceptedFluid.isFluidEqual(resource)) {
            return 0;
        }

        return super.fill(resource, action);
    }

    public void reset() {
        acceptedFluid = null;
    }

    public void setAcceptedFluid(@Nullable Fluid fluid) {
        acceptedFluid = fluid == null
                ? null
                : new FluidStack(fluid, 1);
    }

    public void setAcceptedFluid(@Nullable FluidStack fluid) {
        acceptedFluid = fluid == null || fluid.isEmpty()
                ? null
                : new FluidStack(fluid, 1);
    }

    @Nullable
    public FluidStack getAcceptedFluid() {
        return acceptedFluid == null ? null : acceptedFluid.copy();
    }

    @Override
    protected void writeTankToNBT(CompoundTag tag) {
        super.writeTankToNBT(tag);

        if (acceptedFluid != null && !acceptedFluid.isEmpty()) {
            tag.put(NBT_ACCEPTED_FLUID, acceptedFluid.writeToNBT(new CompoundTag()));
        }
    }

    @Override
    protected void readTankFromNBT(CompoundTag tag) {
        super.readTankFromNBT(tag);

        if (!tag.contains(NBT_ACCEPTED_FLUID)) {
            acceptedFluid = null;
            return;
        }

        if (tag.contains(NBT_ACCEPTED_FLUID, CompoundTag.TAG_COMPOUND)) {
            acceptedFluid = FluidStack.loadFluidStackFromNBT(
                    tag.getCompound(NBT_ACCEPTED_FLUID)
            );
        } else if (tag.contains(NBT_ACCEPTED_FLUID, CompoundTag.TAG_STRING)) {
            ResourceLocation fluidId = ResourceLocation.tryParse(
                    tag.getString(NBT_ACCEPTED_FLUID)
            );

            Fluid fluid = fluidId == null
                    ? null
                    : ForgeRegistries.FLUIDS.getValue(fluidId);

            setAcceptedFluid(fluid);
        } else {
            acceptedFluid = null;
        }
    }
}
