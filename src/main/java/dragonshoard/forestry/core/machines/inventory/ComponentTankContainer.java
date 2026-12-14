package dragonshoard.forestry.core.machines.inventory;


import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.power.ITankMachine;
import dragonshoard.forestry.core.machines.power.TankInfo;
import dragonshoard.forestry.core.utils.NBTUtilForestry;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ComponentTankContainer extends MachineComponent implements ITankMachine {

    private static final String TANKS_KEY = "liquidTanks";
    private static final String TANK_INDEX_KEY = "index";

    private final Map<Integer, TankSlot> tanks;
    private final EnumMap<Direction, IFluidHandler> handlers;
    private final IFluidHandler noFacingHandler;
    private boolean loading;

    public ComponentTankContainer(IMachine machine) {
        super(machine);

        this.tanks = new LinkedHashMap<>();
        this.handlers = new EnumMap<>(Direction.class);

        for (Direction facing : Direction.values()) {
            handlers.put(facing, new TankContainer(this, this.tanks, facing));
        }

        this.noFacingHandler = new TankContainer(this, this.tanks, null);
    }

    @Override
    @Deprecated
    public final TankSlot addTank(int index, String name, int capacity) {
        TankSlot tank = new TankSlot(
                index,
                new ResourceLocation("dragonshoard", "gui.tank." + name),
                capacity,
                this::onTankContentsChanged
        );
        this.tanks.put(index, tank);
        return tank;
    }

    @Override
    public final TankSlot addTank(int index, ResourceLocation name, int capacity) {
        TankSlot tank = new TankSlot(
                index,
                name,
                capacity,
                this::onTankContentsChanged
        );
        this.tanks.put(index, tank);
        return tank;
    }

    private int fill(int tankIndex, FluidStack resource, boolean doFill) {
        TankSlot tank = this.tanks.get(tankIndex);

        if (tank == null || resource.isEmpty()
                || !this.isLiquidValidForTank(resource, tankIndex)) {
            return 0;
        }

        int filled = tank.getTank().fill(
                resource,
                doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE
        );

        return filled;
    }

    @Nullable
    private FluidStack drain(int tankIndex, int maxDrain, boolean doDrain) {
        TankSlot tank = this.tanks.get(tankIndex);

        if (tank == null) {
            return FluidStack.EMPTY;
        }

        FluidStack drained = tank.getTank().drain(
                maxDrain,
                doDrain ? FluidAction.EXECUTE : FluidAction.SIMULATE
        );

        return drained;
    }

    @Override
    public void readFromNBT(CompoundTag compound) {
        super.readFromNBT(compound);

        loading = true;
        try {
            NBTUtilForestry.readFromList(compound, TANKS_KEY, tankNBT -> {
                int index = tankNBT.getInt(TANK_INDEX_KEY);
                TankSlot tank = this.tanks.get(index);

                if (tank != null) {
                    tank.readFromNBT(tankNBT);
                }
            });
        } finally {
            loading = false;
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag compound) {
        compound = super.writeToNBT(compound);

        NBTUtilForestry.writeToList(compound, TANKS_KEY, tanks, (index, tank) -> {
            CompoundTag tankNBT = new CompoundTag();
            tankNBT.putInt(TANK_INDEX_KEY, index);
            tank.writeToNBT(tankNBT);
            return tankNBT;
        });

        return compound;
    }

    @Override
    public boolean isTankReadOnly(int index) {
        TankSlot tank = this.tanks.get(index);
        return tank == null || tank.isReadOnly();
    }

    @Override
    public boolean isLiquidValidForTank(FluidStack liquid, int index) {
        TankSlot slot = this.getTankSlot(index);
        return slot != null && slot.isValid(liquid) && !slot.isReadOnly();
    }

    @Override
    public TankInfo[] getTankInfos() {
        return TankInfo.get(this);
    }

    @Override
    public IFluidTank getTank(int index) {
        TankSlot slot = this.tanks.get(index);
        if (slot == null) {
            throw new IndexOutOfBoundsException("No tank registered at index " + index);
        }
        return slot.getTank();
    }

    @Override
    public IFluidTank[] getTanks() {
        List<IFluidTank> tankList = new ArrayList<>();

        for (TankSlot tank : this.tanks.values()) {
            tankList.add(tank.getTank());
        }

        return tankList.toArray(new IFluidTank[0]);
    }

    @Override
    @Nullable
    public TankSlot getTankSlot(int index) {
        return this.tanks.get(index);
    }

    private void onTankContentsChanged() {
        if (!loading) {
            markDirty();
        }
    }

    public void markDirty() {
        getMachine().markDirty();
    }

    @Override
    @Nullable
    public IFluidHandler getHandler(@Nullable Direction from) {
        return from == null ? noFacingHandler : handlers.get(from);
    }

    @Override
    @Nullable
    public IFluidHandler getHandler(int[] targetTanks) {
        Map<Integer, TankSlot> selectedTanks = new HashMap<>();

        for (int index : targetTanks) {
            TankSlot tankSlot = this.tanks.get(index);

            if (tankSlot != null) {
                selectedTanks.put(index, tankSlot);
            }
        }

        return selectedTanks.isEmpty()
                ? null
                : new TankContainer(this, selectedTanks, null);
    }

    private static class TankContainer implements IFluidHandler {

        private final ComponentTankContainer tankContainer;
        private final Map<Integer, TankSlot> tanks;

        @Nullable
        private final Direction from;

        private TankContainer(
                ComponentTankContainer tankContainer,
                Map<Integer, TankSlot> tanks,
                @Nullable Direction from
        ) {
            this.tankContainer = tankContainer;
            this.tanks = tanks;
            this.from = from;
        }

        @Override
        public int getTanks() {
            return this.tanks.size();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            TankSlot slot = getTankAt(tank);
            return slot == null || slot.getContent() == null
                    ? FluidStack.EMPTY
                    : slot.getContent().copy();
        }

        @Override
        public int getTankCapacity(int tank) {
            TankSlot slot = getTankAt(tank);
            return slot == null ? 0 : slot.getTank().getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            TankSlot slot = getTankAt(tank);
            return slot != null
                    && slot.isValid(stack)
                    && !slot.isReadOnly();
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return 0;
            }

            int index = getTankIndexToFill(this.tanks, from, resource);

            if (index < 0) {
                return 0;
            }

            return this.tankContainer.fill(
                    index,
                    resource,
                    action.execute()
            );
        }

        @Override
        @Nullable
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return FluidStack.EMPTY;
            }

            int index = getTankIndexToDrain(this.tanks, from, resource);

            if (index < 0) {
                return FluidStack.EMPTY;
            }

            return this.tankContainer.drain(
                    index,
                    resource.getAmount(),
                    action.execute()
            );
        }

        @Override
        @Nullable
        public FluidStack drain(int maxDrain, FluidAction action) {
            int index = getTankIndexToDrain(this.tanks, from, null);

            if (index < 0) {
                return FluidStack.EMPTY;
            }

            return this.tankContainer.drain(
                    index,
                    maxDrain,
                    action.execute()
            );
        }

        private TankSlot getTankAt(int position) {
            if (position < 0 || position >= this.tanks.size()) {
                return null;
            }

            int current = 0;

            for (TankSlot tank : this.tanks.values()) {
                if (current++ == position) {
                    return tank;
                }
            }

            return null;
        }

        private static int getTankIndexToFill(
                Map<Integer, TankSlot> tanks,
                @Nullable Direction from,
                FluidStack resource
        ) {
            for (TankSlot tank : tanks.values()) {
                FluidStack content = tank.getContent();

                if (tank.isValid(resource)
                        && tank.canInsert(from)
                        && (content == null || content.isEmpty()
                        || content.isFluidEqual(resource))) {
                    return tank.getIndex();
                }
            }

            return -1;
        }

        private static int getTankIndexToDrain(
                Map<Integer, TankSlot> tanks,
                @Nullable Direction from,
                @Nullable FluidStack resource
        ) {
            for (TankSlot tank : tanks.values()) {
                FluidStack content = tank.getContent();

                if (content != null
                        && !content.isEmpty()
                        && tank.canExtract(from)
                        && (resource == null || resource.isFluidEqual(content))) {
                    return tank.getIndex();
                }
            }

            return -1;
        }
    }
}