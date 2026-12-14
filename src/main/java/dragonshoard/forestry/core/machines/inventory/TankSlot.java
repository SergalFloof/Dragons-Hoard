package dragonshoard.forestry.core.machines.inventory;

import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import javax.annotation.Nullable;

public class TankSlot extends BaseSlot<FluidStack> {

    private final FluidTank tank;
    private final Runnable changeListener;

    @Deprecated
    public TankSlot(int index, String name, int capacity) {
        this(index, new ResourceLocation("dragonshoard", "gui.tank." + name), capacity);
    }

    public TankSlot(int index, ResourceLocation name, int capacity) {
        this(index, name, capacity, () -> { });
    }

    public TankSlot(
            int index,
            ResourceLocation name,
            int capacity,
            Runnable changeListener
    ) {
        super(index, name);
        this.changeListener = changeListener;
        this.tank = new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                TankSlot.this.changeListener.run();
            }
        };
    }

    @Override
    public void readFromNBT(CompoundTag compound) {
        FluidStack liquid = FluidStack.loadFluidStackFromNBT(compound);
        this.setContent(liquid);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag compound) {
        FluidStack content = this.getContent();

        if (content != null && !content.isEmpty()) {
            content.writeToNBT(compound);
        }

        return compound;
    }

    @Override
    @Nullable
    public FluidStack getContent() {
        return this.tank.getFluid();
    }

    private void setContent(@Nullable FluidStack stack) {
        this.tank.setFluid(stack);
    }

    public FluidTank getTank() {
        return this.tank;
    }

    @Override
    public String getName() {
        Validator<FluidStack> validator = getValidator();

        if (validator != null) {
            return Translator.translateToLocalFormatted(
            		"dragonshoard.gui.tank.validated",
                    validator.getTooltip()
            );
        }

        if (this.unlocLocation == null) {
            return "";
        }

        return Translator.translateToLocal(this.unlocLocation);
    }
}