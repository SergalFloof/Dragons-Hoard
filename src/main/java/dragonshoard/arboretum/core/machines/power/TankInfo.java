package dragonshoard.arboretum.core.machines.power;

import net.minecraft.nbt.CompoundTag;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;

public class TankInfo implements INbtReadable, INbtWritable {

    @Nullable
    private FluidStack liquid;

    private float capacity;

    public TankInfo(final IFluidTank tank) {
        this.capacity = tank.getCapacity();

        final FluidStack fluid = tank.getFluid();
        this.liquid = fluid == null || fluid.isEmpty() ? null : fluid.copy();
    }

    public TankInfo() {
        this.capacity = 0.0f;
    }

    public static TankInfo[] get(final ITankMachine machine) {
        final IFluidTank[] tanks = machine.getTanks();
        final TankInfo[] info = new TankInfo[tanks.length];

        for (int i = 0; i < info.length; ++i) {
            info[i] = new TankInfo(tanks[i]);
        }

        return info;
    }

    public float getAmount() {
        return this.liquid == null ? 0.0f : this.liquid.getAmount();
    }

    public float getCapacity() {
        return this.capacity;
    }

    public boolean isEmpty() {
        return this.liquid == null || this.liquid.isEmpty();
    }

    public String getName() {
        return this.liquid == null
                ? ""
                : this.liquid.getDisplayName().getString();
    }

    @Override
    public void readFromNBT(final CompoundTag nbt) {
        this.capacity = nbt.getInt("capacity");

        this.liquid = nbt.contains("liquid", CompoundTag.TAG_COMPOUND)
                ? FluidStack.loadFluidStackFromNBT(nbt.getCompound("liquid"))
                : null;

        if (this.liquid != null && this.liquid.isEmpty()) {
            this.liquid = null;
        }
    }

    @Override
    public CompoundTag writeToNBT(final CompoundTag nbt) {
        nbt.putInt("capacity", (int) this.getCapacity());

        if (this.liquid != null && !this.liquid.isEmpty()) {
            final CompoundTag tag = new CompoundTag();
            this.liquid.writeToNBT(tag);
            nbt.put("liquid", tag);
        }

        return nbt;
    }

    @Nullable
    public FluidStack getLiquid() {
        return this.liquid;
    }
}