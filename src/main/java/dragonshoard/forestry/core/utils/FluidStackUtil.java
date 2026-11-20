package dragonshoard.forestry.core.utils;

import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

import javax.annotation.Nullable;
import java.util.Collection;

public class FluidStackUtil {

    public static String toString(FluidStack fluidStack) {
        if (fluidStack == null || fluidStack.isEmpty()) {
            return "null";
        }

        CompoundTag tag = fluidStack.getTag();

        return BuiltInRegistries.FLUID.getKey(fluidStack.getFluid())
                + ":" + fluidStack.getAmount()
                + (tag != null ? ":" + tag : "");
    }

    public static NonNullList<FluidStack> removeEqualFluids(
            Collection<FluidStack> fluidStacks
    ) {
        NonNullList<FluidStack> dedupedFluidStacks = NonNullList.create();

        for (FluidStack fluidStack : fluidStacks) {
            if (fluidStack != null && !containsEqualFluid(dedupedFluidStacks, fluidStack)) {
                dedupedFluidStacks.add(fluidStack.copy());
            }
        }

        return dedupedFluidStacks;
    }

    public static boolean containsEqualFluid(
            NonNullList<FluidStack> fluidStacks,
            FluidStack query
    ) {
        if (query == null || query.isEmpty()) {
            return false;
        }

        for (FluidStack fluidStack : fluidStacks) {
            if (fluidStack.isFluidEqual(query)) {
                return true;
            }
        }

        return false;
    }

    @Nullable
    public static ItemStack getContainer(FluidStack fluidStack) {
        if (fluidStack == null || fluidStack.isEmpty()) {
            return null;
        }

        ItemStack[] containers = {
                new ItemStack(Items.GLASS_BOTTLE),
                new ItemStack(Items.BUCKET)
        };

        for (ItemStack container : containers) {
            LazyOptional<IFluidHandlerItem> handlerOptional =
                    FluidUtil.getFluidHandler(container);

            IFluidHandlerItem fluidHandler = handlerOptional.orElse(null);

            if (fluidHandler != null
                    && fluidHandler.fill(
                            fluidStack.copy(),
                            IFluidHandlerItem.FluidAction.EXECUTE
                    ) > 0) {
                return fluidHandler.getContainer();
            }
        }

        return null;
    }
}