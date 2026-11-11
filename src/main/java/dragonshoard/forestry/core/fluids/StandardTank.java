package dragonshoard.forestry.core.fluids;

import javax.annotation.Nullable;

import net.minecraft.world.item.Rarity;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.gui.tooltips.ToolTip;
import dragonshoard.forestry.core.network.IStreamable;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.utils.Translator;

public class StandardTank extends FluidTank implements IStreamable {
    private static final int DEFAULT_COLOR = 0xFFFFFF;

    private ITankUpdateHandler tankUpdateHandler = FakeTankUpdateHandler.instance;
    private int tankIndex;
    private boolean canFill = true;
    private boolean canDrain = true;

    @OnlyIn(Dist.CLIENT)
    @Nullable
    protected ToolTip toolTip;

    public StandardTank(int capacity, boolean canFill, boolean canDrain) {
        super(capacity);
        this.canFill = canFill;
        this.canDrain = canDrain;
    }

    public StandardTank(int capacity) {
        super(capacity);
    }

    public void setTankIndex(int index) {
        this.tankIndex = index;
    }

    public void setTankUpdateHandler(TankManager tankUpdateHandler) {
        this.tankUpdateHandler = tankUpdateHandler;
    }

    public int getTankIndex() {
        return tankIndex;
    }

    public int getColor() {
        FluidStack fluidStack = getFluid();

        if (fluidStack == null || fluidStack.isEmpty()) {
            return DEFAULT_COLOR;
        }

        return net.minecraft.world.level.material.MapColor.WATER.col;
    }

    public boolean isEmpty() {
        FluidStack fluidStack = getFluid();
        return fluidStack == null || fluidStack.isEmpty();
    }

    public boolean isFull() {
        return getFluidAmount() >= getCapacity();
    }

    public int getRemainingSpace() {
        return getCapacity() - getFluidAmount();
    }

    @Nullable
    public net.minecraft.world.level.material.Fluid getFluidType() {
        FluidStack fluidStack = getFluid();
        return fluidStack == null || fluidStack.isEmpty()
                ? null
                : fluidStack.getFluid();
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        int filled = super.fill(resource, action);

        if (action.execute() && filled > 0) {
            tankUpdateHandler.updateTankLevels(this);
        }

        return filled;
    }

    @Override
    @Nullable
    public FluidStack drain(int maxDrain, FluidAction action) {
        FluidStack drained = super.drain(maxDrain, action);

        if (action.execute() && drained != null && !drained.isEmpty()) {
            tankUpdateHandler.updateTankLevels(this);
        }

        return drained;
    }

    @Override
    @Nullable
    public FluidStack drain(FluidStack resource, FluidAction action) {
        FluidStack drained = super.drain(resource, action);

        if (action.execute() && drained != null && !drained.isEmpty()) {
            tankUpdateHandler.updateTankLevels(this);
        }

        return drained;
    }

    @Override
    public String toString() {
        FluidStack fluidStack = getFluid();

        String fluidName = fluidStack != null && !fluidStack.isEmpty()
                ? fluidStack.getFluid().getFluidType().getDescriptionId()
                : "Empty";

        return String.format(
                "Tank: %s, %d/%d",
                fluidName,
                getFluidAmount(),
                getCapacity()
        );
    }

    protected boolean hasFluid() {
        FluidStack fluidStack = getFluid();
        return fluidStack != null && !fluidStack.isEmpty();
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        data.writeFluidStack(getFluid());
    }

    @Override
    public void readData(PacketBufferForestry data) {
        FluidStack fluidStack = data.readFluidStack();
        setFluid(fluidStack == null ? FluidStack.EMPTY : fluidStack);
    }

    @OnlyIn(Dist.CLIENT)
    public ToolTip getToolTip() {
        if (toolTip == null) {
            toolTip = new TankToolTip(this);
        }

        return toolTip;
    }

    @OnlyIn(Dist.CLIENT)
    protected void refreshTooltip() {
        ToolTip tooltip = getToolTip();
        tooltip.clear();

        int amount = 0;
        FluidStack fluidStack = getFluid();

        if (fluidStack != null && !fluidStack.isEmpty()) {
            var fluid = fluidStack.getFluid();
            Rarity rarity = fluid.getFluidType().getRarity();

            if (rarity == null) {
                rarity = Rarity.COMMON;
            }

            tooltip.add(
                    fluidStack.getFluid().getFluidType().getDescription().getString(),
                    rarity.color
            );

            amount = fluidStack.getAmount();
        }

        String liquidAmount = Translator.translateToLocalFormatted(
                "for.gui.tooltip.liquid.amount",
                amount,
                getCapacity()
        );

        tooltip.add(liquidAmount);
    }

    @OnlyIn(Dist.CLIENT)
    private static class TankToolTip extends ToolTip {
        private final StandardTank standardTank;

        public TankToolTip(StandardTank standardTank) {
            this.standardTank = standardTank;
        }

        @Override
        public void refresh() {
            standardTank.refreshTooltip();
        }
    }
    
    public boolean canFill() {
        return canFill;
    }

    public boolean canDrain() {
        return canDrain;
    }

    public boolean canFillFluidType(FluidStack fluidStack) {
        return canFill
                && fluidStack != null
                && !fluidStack.isEmpty()
                && isFluidValid(fluidStack);
    }

    public boolean canDrainFluidType(FluidStack fluidStack) {
        FluidStack contents = getFluid();

        return canDrain
                && fluidStack != null
                && !fluidStack.isEmpty()
                && contents != null
                && !contents.isEmpty()
                && contents.isFluidEqual(fluidStack);
    }
}