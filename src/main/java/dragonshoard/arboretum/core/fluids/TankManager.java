
package dragonshoard.arboretum.core.fluids;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.capability.IFluidHandler;
import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.packets.PacketTankLevelUpdate;
import dragonshoard.arboretum.core.render.EnumTankLevel;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.tiles.IRenderableTile;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.util.CoreFluidUtil;

public class TankManager implements ITankManager, ITankUpdateHandler,
        IStreamable, INbtWritable, INbtReadable {

    private final List<StandardTank> tanks = new ArrayList<>();

    private final Table<AbstractContainerMenu, Integer, FluidStack> previousFluidStacks =
            HashBasedTable.create();

    @Nullable
    private final ILiquidTankTile tile;

    private final List<EnumTankLevel> tankLevels = new ArrayList<>();

    public TankManager() {
        this.tile = null;
    }

    public TankManager(ILiquidTankTile tile, StandardTank... tanks) {
        this.tile = tile;
        addAll(Arrays.asList(tanks));
    }

    public final boolean addAll(Collection<? extends StandardTank> collection) {
        boolean addedAll = true;

        for (StandardTank tank : collection) {
            addedAll &= add(tank);
        }

        return addedAll;
    }

    public boolean add(StandardTank tank) {
        boolean added = tanks.add(tank);

        if (added) {
            int index = tanks.size() - 1;
            tank.setTankUpdateHandler(this);
            tank.setTankIndex(index);
            tankLevels.add(EnumTankLevel.rateTankLevel(tank));
        }

        return added;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag data) {
        ListTag tagList = new ListTag();

        for (int slot = 0; slot < tanks.size(); slot++) {
            StandardTank tank = tanks.get(slot);

            if (!tank.isEmpty()) {
                CompoundTag tankTag = new CompoundTag();
                tankTag.putInt("tank", slot);
                tank.writeToNBT(tankTag);
                tagList.add(tankTag);
            }
        }

        data.put("tanks", tagList);
        return data;
    }

    @Override
    public void readFromNBT(CompoundTag data) {
        ListTag tagList = data.getList("tanks", CompoundTag.TAG_COMPOUND);

        for (int i = 0; i < tagList.size(); i++) {
            CompoundTag tankTag = tagList.getCompound(i);
            int slot = tankTag.getInt("tank");

            if (slot >= 0 && slot < tanks.size()) {
                StandardTank tank = tanks.get(slot);
                tank.readFromNBT(tankTag);
                updateTankLevels(tank, false);
            }
        }
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        for (StandardTank tank : tanks) {
            tank.writeData(data);
        }
    }

    @Override
    public void readData(PacketBufferForestry data) {
        for (StandardTank tank : tanks) {
            tank.readData(data);
        }
    }

    @Override
    public void containerAdded(AbstractContainerMenu container) {
        sendTankUpdate(container, List.of());
    }

    @Override
    public void containerRemoved(AbstractContainerMenu container) {
        previousFluidStacks.row(container).clear();
    }

    @Override
    public void sendTankUpdate(
            AbstractContainerMenu container,
            List<DataSlot> tankData
    ) {
        for (StandardTank tank : tanks) {
            int index = tank.getTankIndex();
            FluidStack fluid = tank.getFluid();
            FluidStack previous = previousFluidStacks.get(container, index);

            if (CoreFluidUtil.areFluidStacksEqual(fluid, previous)) {
                continue;
            }

            if (tile != null && tile instanceof BlockEntity blockEntity
                    && blockEntity.getLevel() != null) {
                IForestryPacketClient packet =
                        new PacketTankLevelUpdate(tile, index, fluid);

                NetworkUtil.sendNetworkPacket(
                        packet,
                        blockEntity.getBlockPos(),
                        blockEntity.getLevel()
                );
            }

            if (fluid == null || fluid.isEmpty()) {
                previousFluidStacks.remove(container, index);
            } else {
                previousFluidStacks.put(container, index, fluid.copy());
            }
        }
    }

    @Override
    public void processTankUpdate(int tankIndex, @Nullable FluidStack contents) {
        if (tankIndex < 0 || tankIndex >= tanks.size()) {
            return;
        }

        tanks.get(tankIndex).setFluid(
                contents == null ? FluidStack.EMPTY : contents.copy()
        );
    }

    @Override
    public IFluidTank getTank(int tankIndex) {
        return tanks.get(tankIndex);
    }

    @Override
    public int getTanks() {
        return tanks.size();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        if (tank < 0 || tank >= tanks.size()) {
            return FluidStack.EMPTY;
        }

        FluidStack fluid = tanks.get(tank).getFluid();
        return fluid == null ? FluidStack.EMPTY : fluid;
    }

    @Override
    public int getTankCapacity(int tank) {
        if (tank < 0 || tank >= tanks.size()) {
            return 0;
        }

        return tanks.get(tank).getCapacity();
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        if (tank < 0 || tank >= tanks.size()) {
            return false;
        }

        return tanks.get(tank).canFillFluidType(stack);
    }

    @Override
    public int fill(FluidStack resource, IFluidHandler.FluidAction action) {
        if (resource == null || resource.isEmpty()) {
            return 0;
        }

        for (StandardTank tank : tanks) {
            if (tank.canFillFluidType(resource)) {
                int filled = tank.fill(resource, action);

                if (filled > 0) {
                    return filled;
                }
            }
        }

        return 0;
    }

    public int fill(int tankIndex, FluidStack resource, boolean doFill) {
        if (tankIndex < 0 || tankIndex >= tanks.size()) {
            return 0;
        }

        StandardTank tank = tanks.get(tankIndex);

        if (!tank.canFill()) {
            return 0;
        }

        return tank.fill(
                resource,
                doFill
                        ? IFluidHandler.FluidAction.EXECUTE
                        : IFluidHandler.FluidAction.SIMULATE
        );
    }

    @Override
    @Nullable
    public FluidStack drain(
            int maxDrain,
            IFluidHandler.FluidAction action
    ) {
        if (maxDrain <= 0) {
            return FluidStack.EMPTY;
        }

        for (StandardTank tank : tanks) {
            if (tank.canDrain()) {
                FluidStack drained = tank.drain(maxDrain, action);

                if (drained != null && !drained.isEmpty()) {
                    return drained;
                }
            }
        }

        return FluidStack.EMPTY;
    }

    @Nullable
    public FluidStack drain(
            int tankIndex,
            int maxDrain,
            boolean doDrain
    ) {
        if (tankIndex < 0 || tankIndex >= tanks.size()) {
            return null;
        }

        StandardTank tank = tanks.get(tankIndex);

        if (!tank.canDrain()) {
            return null;
        }

        return tank.drain(
                maxDrain,
                doDrain
                        ? IFluidHandler.FluidAction.EXECUTE
                        : IFluidHandler.FluidAction.SIMULATE
        );
    }

    @Override
    @Nullable
    public FluidStack drain(
            FluidStack resource,
            IFluidHandler.FluidAction action
    ) {
        if (resource == null || resource.isEmpty()) {
            return FluidStack.EMPTY;
        }

        for (StandardTank tank : tanks) {
            if (tank.canDrainFluidType(resource)) {
                FluidStack drained = tank.drain(resource, action);

                if (drained != null && !drained.isEmpty()) {
                    return drained;
                }
            }
        }

        return FluidStack.EMPTY;
    }

    @Override
    public boolean canFillFluidType(FluidStack fluidStack) {
        for (StandardTank tank : tanks) {
            if (tank.canFillFluidType(fluidStack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean canDrainFluidType(FluidStack fluidStack) {
        for (StandardTank tank : tanks) {
            if (tank.canDrainFluidType(fluidStack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void updateTankLevels(StandardTank tank) {
        // FluidTank mutations must dirty the owning block entity even when
        // the tile has no tank renderer or its visual level did not change.
        if (tile != null) {
            tile.onTankContentsChanged();
        }

        updateTankLevels(tank, true);
    }

    private void updateTankLevels(StandardTank tank, boolean sendUpdate) {
        if (!(tile instanceof IRenderableTile)) {
            return;
        }

        int tankIndex = tank.getTankIndex();
        EnumTankLevel tankLevel = EnumTankLevel.rateTankLevel(tank);

        if (tankIndex >= 0 && tankIndex < tankLevels.size()
                && tankLevel != tankLevels.get(tankIndex)) {
            tankLevels.set(tankIndex, tankLevel);

            if (sendUpdate && tile instanceof BlockEntity blockEntity
                    && blockEntity.getLevel() != null) {
                PacketTankLevelUpdate packet = new PacketTankLevelUpdate(
                        tile, tankIndex, tank.getFluid()
                );

                NetworkUtil.sendNetworkPacket(
                        packet,
                        blockEntity.getBlockPos(),
                        blockEntity.getLevel()
                );
            }
        }
    }
}