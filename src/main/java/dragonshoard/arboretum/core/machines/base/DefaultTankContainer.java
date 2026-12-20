package dragonshoard.arboretum.core.machines.base;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.capability.IFluidHandler;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.machines.inventory.TankSlot;
import dragonshoard.arboretum.core.machines.power.ITankMachine;
import dragonshoard.arboretum.core.machines.power.TankInfo;

public class DefaultTankContainer implements ITankMachine {

    public static final DefaultTankContainer INSTANCE = new DefaultTankContainer();

    private DefaultTankContainer() {
    }

    @Override
    public TankInfo[] getTankInfos() {
        return new TankInfo[0];
    }

    @Override
    public boolean isTankReadOnly(int index) {
        return false;
    }

    @Override
    public boolean isLiquidValidForTank(FluidStack liquid, int index) {
        return false;
    }

    @Override
    @Deprecated
    public TankSlot addTank(int index, String name, int capacity) {
        return null;
    }

    @Override
    public TankSlot addTank(int index, ResourceLocation name, int capacity) {
        return null;
    }

    @Override
    public IFluidTank getTank(int index) {
        return null;
    }

    @Override
    @Nullable
    public TankSlot getTankSlot(int index) {
        return null;
    }

    @Override
    @Nullable
    public IFluidHandler getHandler(@Nullable Direction from) {
        return null;
    }

    @Override
    @Nullable
    public IFluidHandler getHandler(int[] targetTanks) {
        return null;
    }

    @Override
    public IFluidTank[] getTanks() {
        return new IFluidTank[0];
    }
}