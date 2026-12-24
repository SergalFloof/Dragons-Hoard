
package dragonshoard.core.fluid;

import dragonshoard.api.core.IFluidFilter;
import dragonshoard.api.core.IFluidHandlerAdv;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.Nonnull;

import net.minecraft.nbt.CompoundTag;

import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.fluids.FluidStack;

public class TankManager extends AbstractList<Tank>
        implements IFluidHandlerAdv, INBTSerializable<CompoundTag> {

    private final List<Tank> tanks = new ArrayList<>();

    public TankManager(Tank... tanks) {
        this.tanks.addAll(Arrays.asList(tanks));
    }

    public TankManager() {
    }

    @Override
    public Tank get(int index) {
        return tanks.get(index);
    }

    @Override
    public int size() {
        return tanks.size();
    }

    @Override
    public Tank set(int index, Tank tank) {
        return tanks.set(index, tank);
    }

    @Override
    public void add(int index, Tank tank) {
        tanks.add(index, tank);
    }

    @Override
    public Tank remove(int index) {
        return tanks.remove(index);
    }

    public void addAll(Tank... values) {
        tanks.addAll(Arrays.asList(values));
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource == null || resource.isEmpty()) {
            return 0;
        }

        int remaining = resource.getAmount();

        for (Tank tank : tanks) {
            if (remaining <= 0) {
                break;
            }

            FluidStack toFill = resource.copy();
            toFill.setAmount(remaining);

            int accepted = tank.fill(toFill, action);
            remaining -= accepted;
        }

        return resource.getAmount() - remaining;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource == null || resource.isEmpty()) {
            return FluidStack.EMPTY;
        }

        int remaining = resource.getAmount();
        FluidStack result = FluidStack.EMPTY;

        for (Tank tank : tanks) {
            if (remaining <= 0) {
                break;
            }

            FluidStack current = tank.getFluid();

            if (current.isEmpty() || !current.isFluidEqual(resource)) {
                continue;
            }

            FluidStack drained = tank.drain(remaining, action);
            if (drained.isEmpty()) {
                continue;
            }

            if (result.isEmpty()) {
                result = drained.copy();
            } else {
                result.setAmount(result.getAmount() + drained.getAmount());
            }

            remaining -= drained.getAmount();
        }

        return result;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (maxDrain <= 0) {
            return FluidStack.EMPTY;
        }

        int remaining = maxDrain;
        FluidStack result = FluidStack.EMPTY;

        for (Tank tank : tanks) {
            if (remaining <= 0) {
                break;
            }

            FluidStack current = tank.getFluid();
            if (current.isEmpty()) {
                continue;
            }

            if (!result.isEmpty() && !result.isFluidEqual(current)) {
                continue;
            }

            FluidStack drained = tank.drain(remaining, action);
            if (drained.isEmpty()) {
                continue;
            }

            if (result.isEmpty()) {
                result = drained.copy();
            } else {
                result.setAmount(result.getAmount() + drained.getAmount());
            }

            remaining -= drained.getAmount();
        }

        return result;
    }

    @Override
    public FluidStack drain(
            IFluidFilter filter,
            int maxDrain,
            boolean doDrain
    ) {
        if (filter == null || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }

        int remaining = maxDrain;
        FluidStack result = FluidStack.EMPTY;
        FluidAction action = doDrain
                ? FluidAction.EXECUTE
                : FluidAction.SIMULATE;

        for (Tank tank : tanks) {
            if (remaining <= 0) {
                break;
            }

            FluidStack current = tank.getFluid();
            if (current.isEmpty() || !filter.matches(current)) {
                continue;
            }

            if (!result.isEmpty() && !result.isFluidEqual(current)) {
                continue;
            }

            FluidStack drained = tank.drain(remaining, action);
            if (drained.isEmpty()) {
                continue;
            }

            if (result.isEmpty()) {
                result = drained.copy();
            } else {
                result.setAmount(result.getAmount() + drained.getAmount());
            }

            remaining -= drained.getAmount();
        }

        return result;
    }

    @Override
    public int getTanks() {
        return tanks.size();
    }

    @Override
    @Nonnull
    public FluidStack getFluidInTank(int tank) {
        return tanks.get(tank).getFluid();
    }

    @Override
    public int getTankCapacity(int tank) {
        return tanks.get(tank).getCapacity();
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return tanks.get(tank).isFluidValid(0, stack);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();

        for (Tank tank : tanks) {
            tag.put(tank.getTankName(), tank.serializeNBT());
        }

        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        for (Tank tank : tanks) {
            if (tag.contains(tank.getTankName(), CompoundTag.TAG_COMPOUND)) {
                tank.readFromNBT(tag.getCompound(tank.getTankName()));
            }
        }
    }
}
