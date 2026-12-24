
package dragonshoard.core.fluid;

import dragonshoard.api.core.IFluidFilter;
import dragonshoard.api.core.IFluidHandlerAdv;

import java.util.Objects;
import java.util.function.Predicate;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public class Tank extends FluidTank implements IFluidHandlerAdv {

    public static final String DEFAULT_HELP_KEY = "buildcraft.help.tank.generic";

    public int colorRenderCache = 0xFFFFFF;

    @Nonnull
    private final String name;

    @Nonnull
    private Predicate<FluidStack> filter;

    @Nullable
    protected final BlockEntity tile;

    public int clientAmount = 0;

    @Nullable
    protected FluidStack clientFluid;

    public Tank(@Nonnull String name, int capacity, @Nullable BlockEntity tile) {
        this(name, capacity, tile, null);
    }

    public Tank(
            @Nonnull String name,
            int capacity,
            @Nullable BlockEntity tile,
            @Nullable Predicate<FluidStack> filter
    ) {
        super(capacity);
        this.name = Objects.requireNonNull(name, "name");
        this.tile = tile;
        this.filter = filter == null ? fluid -> true : filter;
    }

    public void setFilter(@Nonnull Predicate<FluidStack> filter) {
        this.filter = Objects.requireNonNull(filter, "filter");
    }

    @Nonnull
    public String getTankName() {
        return name;
    }

    public boolean isEmpty() {
        return getFluid().isEmpty();
    }

    public boolean isFull() {
        return !getFluid().isEmpty()
                && getFluidAmount() >= getCapacity();
    }

    @Nullable
    public Fluid getFluidType() {
        FluidStack stack = getFluid();
        return stack.isEmpty() ? null : stack.getFluid();
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        writeToNBT(tag);
        return tag;
    }

    public final CompoundTag writeToNBT(CompoundTag tag) {
        super.writeToNBT(tag);
        writeTankToNBT(tag);
        return tag;
    }

    public final FluidTank readFromNBT(CompoundTag tag) {
        if (tag.contains(name, CompoundTag.TAG_COMPOUND)) {
            CompoundTag tankData = tag.getCompound(name);
            super.readFromNBT(tankData);
            readTankFromNBT(tankData);
        } else {
            super.readFromNBT(tag);
            readTankFromNBT(tag);
        }
        return this;
    }

    protected void writeTankToNBT(CompoundTag tag) {
    }

    protected void readTankFromNBT(CompoundTag tag) {
    }

    public boolean canFillFluidType(@Nullable FluidStack stack) {
        return stack != null
                && !stack.isEmpty()
                && super.isFluidValid(0, stack)
                && filter.test(stack);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return tank == 0 && canFillFluidType(stack);
    }

    @Override
    public int fill(FluidStack resource, IFluidHandler.FluidAction action) {
        if (!canFillFluidType(resource)) {
            return 0;
        }
        return super.fill(resource, action);
    }

    public int fill(FluidStack resource, boolean doFill) {
        return fill(
                resource,
                doFill
                        ? IFluidHandler.FluidAction.EXECUTE
                        : IFluidHandler.FluidAction.SIMULATE
        );
    }

    public FluidStack drain(
            IFluidFilter drainFilter,
            int maxDrain,
            boolean doDrain
    ) {
        if (drainFilter == null || getFluid().isEmpty()
                || !drainFilter.matches(getFluid())) {
            return FluidStack.EMPTY;
        }

        return drain(
                maxDrain,
                doDrain
                        ? IFluidHandler.FluidAction.EXECUTE
                        : IFluidHandler.FluidAction.SIMULATE
        );
    }

    public FluidStack drain(int maxDrain, boolean doDrain) {
        return super.drain(
                maxDrain,
                doDrain
                        ? IFluidHandler.FluidAction.EXECUTE
                        : IFluidHandler.FluidAction.SIMULATE
        );
    }

    @Override
    protected void onContentsChanged() {
        super.onContentsChanged();

        if (tile != null) {
            tile.setChanged();
        }
    }

    @Override
    public String toString() {
        return "Tank [" + getContentsString() + "]";
    }

    public String getContentsString() {
        FluidStack stack = getFluid();

        if (stack.isEmpty()) {
            return "0 / " + getCapacity() + " mB";
        }

        return stack.getFluid().getFluidType().getDescription(stack).getString()
                + " (" + getFluidAmount() + " / " + getCapacity() + " mB)";
    }

    @Nullable
    public FluidStack getFluidForRender() {
        if (clientFluid == null || clientFluid.isEmpty() || clientAmount <= 0) {
            return null;
        }

        FluidStack result = clientFluid.copy();
        result.setAmount(clientAmount);
        return result;
    }

    public int getClientAmount() {
        return clientAmount;
    }

    public String getDebugString() {
        FluidStack stack = getFluidForRender();

        if (stack == null || stack.isEmpty()) {
            stack = getFluid();
        }

        String fluidName = stack.isEmpty()
                ? "n/a"
                : stack.getFluid().getFluidType().getDescription().getString();

        return getFluidAmount() + " / " + getCapacity()
                + " mB of " + fluidName;
    }
}
