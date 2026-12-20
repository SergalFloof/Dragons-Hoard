package dragonshoard.arboretum.core.machines.base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.WorldlyContainer;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.inventory.IInventoryMachine;
import dragonshoard.arboretum.core.machines.inventory.TankSlot;
import dragonshoard.arboretum.core.machines.power.IPoweredMachine;
import dragonshoard.arboretum.core.machines.power.ITankMachine;
import dragonshoard.arboretum.core.machines.power.PowerInfo;
import dragonshoard.arboretum.core.machines.power.PowerInterface;
import dragonshoard.arboretum.core.machines.power.TankInfo;

import java.util.ArrayList;
import java.util.List;

public class TileEntityMachineBase extends BlockEntity
        implements IInventoryMachine, ITankMachine, IPoweredMachine {

    private final List<LazyOptional<?>> capabilityCache = new ArrayList<>();

    protected TileEntityMachineBase(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    @Override
    public IInventoryMachine getInventory() {
        IInventoryMachine inventory =
                Machine.getInterface(IInventoryMachine.class, this);

        return inventory == null || inventory == this
                ? new DefaultMachineInventory()
                : inventory;
    }

    public ITankMachine getTankContainer() {
        ITankMachine tankContainer =
                Machine.getInterface(ITankMachine.class, this);

        return tankContainer == null || tankContainer == this
                ? DefaultTankContainer.INSTANCE
                : tankContainer;
    }

    public IPoweredMachine getPower() {
        IPoweredMachine power =
                Machine.getInterface(IPoweredMachine.class, this);

        return power == null || power == this
                ? DefaultPower.INSTANCE
                : power;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return getInventory().removeItemNoUpdate(index);
    }

    @Override
    public boolean stillValid(Player player) {
        return level != null
                && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(
                        worldPosition.getX() + 0.5D,
                        worldPosition.getY() + 0.5D,
                        worldPosition.getZ() + 0.5D
                ) <= 64.0D
                && getInventory().stillValid(player);
    }

    @Override
    public void setChanged() {
        // Machine components notify the machine when their contents change.
        // Do not notify the inventory again here, as Machine.markDirty()
        // calls this method and would otherwise recurse indefinitely.
        super.setChanged();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return getInventory().getSlotsForFace(side);
    }

    @Override
    public boolean canPlaceItemThroughFace(
            int slot,
            ItemStack stack,
            Direction direction
    ) {
        return getInventory().canPlaceItemThroughFace(
                slot, stack, direction
        );
    }

    @Override
    public boolean canTakeItemThroughFace(
            int slot,
            ItemStack stack,
            Direction direction
    ) {
        return getInventory().canTakeItemThroughFace(
                slot, stack, direction
        );
    }

    @Override
    public PowerInfo getPowerInfo() {
        return getPower().getPowerInfo();
    }

    @Override
    public TankInfo[] getTankInfos() {
        return getTankContainer().getTankInfos();
    }

    @Override
    public boolean isTankReadOnly(int index) {
        return getTankContainer().isTankReadOnly(index);
    }

    @Override
    public boolean isLiquidValidForTank(FluidStack liquid, int index) {
        return getTankContainer().isLiquidValidForTank(liquid, index);
    }

    @Override
    @Deprecated
    public TankSlot addTank(int index, String name, int capacity) {
        return getTankContainer().addTank(index, name, capacity);
    }

    @Override
    public TankSlot addTank(
            int index,
            ResourceLocation name,
            int capacity
    ) {
        return getTankContainer().addTank(index, name, capacity);
    }

    @Override
    public IFluidTank getTank(int index) {
        return getTankContainer().getTank(index);
    }

    @Override
    @Nullable
    public TankSlot getTankSlot(int index) {
        return getTankContainer().getTankSlot(index);
    }

    @Override
    public IFluidTank[] getTanks() {
        return getTankContainer().getTanks();
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        return getPower().receiveEnergy(maxReceive, simulate);
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        return getPower().extractEnergy(maxExtract, simulate);
    }

    @Override
    public int getEnergyStored() {
        return getPower().getEnergyStored();
    }

    @Override
    public int getMaxEnergyStored() {
        return getPower().getMaxEnergyStored();
    }

    @Override
    public boolean canExtract() {
        return getPower().canExtract();
    }

    @Override
    public boolean canReceive() {
        return getPower().canReceive();
    }

    @Override
    public PowerInterface getInterface() {
        return getPower().getInterface();
    }

    @Override
    @Nullable
    public IFluidHandler getHandler(@Nullable Direction from) {
        return getTankContainer().getHandler(from);
    }

    @Override
    @Nullable
    public IFluidHandler getHandler(int[] targetTanks) {
        return getTankContainer().getHandler(targetTanks);
    }

    private <T> LazyOptional<T> trackCapability(
            LazyOptional<T> capability
    ) {
        capabilityCache.add(capability);
        return capability;
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction side
    ) {
        if (capability == ForgeCapabilities.ENERGY) {
            return trackCapability(
                    ForgeCapabilities.ENERGY.orEmpty(
                            capability,
                            LazyOptional.of(() -> (IEnergyStorage) this)
                    )
            );
        }

        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            LazyOptional<IItemHandler> itemHandler;

            if (side != null) {
                itemHandler = LazyOptional.of(
                        () -> new SidedInvWrapper(
                                (WorldlyContainer) getInventory(),
                                side
                        )
                );
            } else {
                itemHandler = LazyOptional.of(
                        () -> new InvWrapper(getInventory())
                );
            }

            return trackCapability(
                    ForgeCapabilities.ITEM_HANDLER.orEmpty(
                            capability,
                            itemHandler
                    )
            );
        }

        if (capability == ForgeCapabilities.FLUID_HANDLER
                && getTankContainer() != DefaultTankContainer.INSTANCE) {
            return trackCapability(
                    ForgeCapabilities.FLUID_HANDLER.orEmpty(
                            capability,
                            LazyOptional.<IFluidHandler>of(() -> getHandler(side))
                    )
            );
        }

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();

        for (LazyOptional<?> capability : capabilityCache) {
            capability.invalidate();
        }

        capabilityCache.clear();
    }
}