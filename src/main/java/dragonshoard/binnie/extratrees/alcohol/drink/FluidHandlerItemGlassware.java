
package dragonshoard.binnie.extratrees.alcohol.drink;

import dragonshoard.binnie.extratrees.alcohol.GlasswareType;
import dragonshoard.forestry.core.fluids.DrinkManager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;

public class FluidHandlerItemGlassware extends FluidHandlerItemStack {

    public FluidHandlerItemGlassware(
            ItemStack container,
            GlasswareType glasswareType
    ) {
        super(container, glasswareType.getCapacity());
    }

    private boolean contentsAllowed(FluidStack fluidStack) {
        return !fluidStack.isEmpty()
                && DrinkManager.getLiquid(fluidStack) != null;
    }

    @Override
    public boolean canFillFluidType(FluidStack fluid) {
        return contentsAllowed(fluid);
    }

    @Override
    public boolean canDrainFluidType(FluidStack fluid) {
        return contentsAllowed(fluid);
    }
}
