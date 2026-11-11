
package dragonshoard.forestry.core.items;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;

import dragonshoard.forestry.core.config.Config;

public class FluidHandlerItemForestry extends FluidHandlerItemStack.Consumable {

    private final EnumContainerType containerType;

    public FluidHandlerItemForestry(
            ItemStack container,
            EnumContainerType containerType
    ) {
        super(container, FluidType.BUCKET_VOLUME);
        this.containerType = containerType;
    }

    private boolean contentsAllowed(FluidStack fluidStack) {
        if (fluidStack.isEmpty()) {
            return false;
        }

        switch (containerType) {
            case CAPSULE:
                return fluidStack.getFluid()
                        .getFluidType()
                        .getTemperature(fluidStack) < 310.15;
            default:
                return true;
        }
    }

    @Override
    public boolean canFillFluidType(FluidStack fluid) {
        return contentsAllowed(fluid);
    }

    @Override
    public boolean canDrainFluidType(FluidStack fluid) {
        return contentsAllowed(fluid);
    }

    @Override
    protected void setFluid(FluidStack fluid) {
        super.setFluid(fluid);
        container.setDamageValue(1);
    }

    @Override
    protected void setContainerToEmpty() {
        if (Config.nonConsumableCapsules) {
            container.getOrCreateTag().remove(FLUID_NBT_KEY);
            container.setDamageValue(0);
        } else {
            super.setContainerToEmpty();
        }
    }
}
