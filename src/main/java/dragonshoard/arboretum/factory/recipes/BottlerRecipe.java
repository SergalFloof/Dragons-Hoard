
package dragonshoard.arboretum.factory.recipes;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

public class BottlerRecipe {

    @Nullable
    public static BottlerRecipe createEmptyingRecipe(ItemStack filled) {
        ItemStack empty = filled.copy();
        empty.setCount(1);

        IFluidHandlerItem fluidHandler =
                FluidUtil.getFluidHandler(empty).orElse(null);

        if (fluidHandler == null) {
            return null;
        }

        FluidStack drained = fluidHandler.drain(
                Integer.MAX_VALUE,
                IFluidHandler.FluidAction.EXECUTE
        );

        if (!drained.isEmpty()) {
            return new BottlerRecipe(
                    fluidHandler.getContainer(),
                    drained,
                    filled,
                    false
            );
        }

        return null;
    }

    @Nullable
    public static BottlerRecipe createFillingRecipe(
            Fluid fluid,
            ItemStack empty
    ) {
        ItemStack filled = empty.copy();
        filled.setCount(1);

        IFluidHandlerItem fluidHandler =
                FluidUtil.getFluidHandler(filled).orElse(null);

        if (fluidHandler == null) {
            return null;
        }

        FluidStack fluidStack = new FluidStack(
                fluid,
                Integer.MAX_VALUE
        );

        int fillAmount = fluidHandler.fill(
                fluidStack,
                IFluidHandler.FluidAction.EXECUTE
        );

        if (fillAmount > 0) {
            return new BottlerRecipe(
                    empty,
                    new FluidStack(fluid, fillAmount),
                    fluidHandler.getContainer(),
                    true
            );
        }

        return null;
    }

    public final FluidStack fluid;
    public final ItemStack inputStack;
    public final ItemStack outputStack;
    public final boolean fillRecipe;

    public BottlerRecipe(
            ItemStack inputStack,
            FluidStack fluid,
            ItemStack outputStack,
            boolean fillRecipe
    ) {
        this.fluid = fluid;
        this.inputStack = inputStack;
        this.outputStack = outputStack;
        this.fillRecipe = fillRecipe;
    }

    public boolean matchEmpty(
            ItemStack emptyCan,
            FluidStack resource
    ) {
        return !emptyCan.isEmpty()
                && emptyCan.is(inputStack.getItem())
                && resource.isFluidEqual(fluid)
                && fillRecipe;
    }

    public boolean matchFilled(ItemStack filledCan) {
        return !outputStack.isEmpty()
                && !fillRecipe
                && outputStack.is(filledCan.getItem());
    }
}
