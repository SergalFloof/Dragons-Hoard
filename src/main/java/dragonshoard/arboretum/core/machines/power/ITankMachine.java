package dragonshoard.arboretum.core.machines.power;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.capability.IFluidHandler;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.machines.inventory.IValidatedTankContainer;
import dragonshoard.arboretum.core.machines.inventory.TankSlot;

public interface ITankMachine extends IValidatedTankContainer {

    TankInfo[] getTankInfos();

    IFluidTank[] getTanks();

    /**
     * @deprecated Use {@link #addTank(int, ResourceLocation, int)} instead.
     */
    @Deprecated
    TankSlot addTank(final int index, final String name, final int capacity);

    TankSlot addTank(
            final int index,
            final ResourceLocation name,
            final int capacity
    );

    IFluidTank getTank(final int index);

    @Nullable
    TankSlot getTankSlot(final int index);

    @Nullable
    IFluidHandler getHandler(@Nullable Direction from);

    @Nullable
    IFluidHandler getHandler(final int[] targetTanks);
}