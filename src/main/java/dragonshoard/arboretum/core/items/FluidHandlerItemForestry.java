
package dragonshoard.arboretum.core.items;

import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.registration.FluidRegistration;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;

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

        if (containerType == EnumContainerType.CAPSULE
                && fluidStack.getFluid()
                        .getFluidType()
                        .getTemperature(fluidStack) >= 310.15) {
            return false;
        }

        dragonshoard.arboretum.core.fluids.FluidType definition =
                FluidRegistration.getDefinition(fluidStack.getFluid());

        return definition == null
                || definition.canPlaceIn(containerType);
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
