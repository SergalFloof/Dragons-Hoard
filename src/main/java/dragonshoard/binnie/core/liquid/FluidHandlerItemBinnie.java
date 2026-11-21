package dragonshoard.binnie.core.liquid;

import dragonshoard.forestry.core.fluids.BinnieFluid;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;

public class FluidHandlerItemBinnie extends FluidHandlerItemStack {

    private final FluidContainerType containerType;

    public FluidHandlerItemBinnie(ItemStack container, FluidContainerType containerType) {
        super(container, FluidType.BUCKET_VOLUME);
        this.containerType = containerType;
    }

    private boolean contentsAllowed(FluidStack fluidStack) {
        if (fluidStack == null || fluidStack.isEmpty()) {
            return false;
        }

        if (fluidStack.getFluid() instanceof BinnieFluid binnieFluid) {
            FluidType definition = binnieFluid.getType();
            return definition.canPlaceIn(containerType);
        }

        return false;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return contentsAllowed(stack);
    }

    @Override
    protected void setContainerToEmpty() {
        super.setContainerToEmpty();
        container.setDamageValue(0);
    }

    @Override
    protected void setFluid(FluidStack fluid) {
        super.setFluid(fluid);
        container.setDamageValue(1);
    }
}