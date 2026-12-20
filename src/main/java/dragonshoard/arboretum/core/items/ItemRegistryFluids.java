package dragonshoard.arboretum.core.items;

import java.util.EnumMap;
import java.util.Map;

import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

public class ItemRegistryFluids extends ItemRegistry {

    public final ItemFluidContainerForestry canEmpty;
    public final ItemFluidContainerForestry waxCapsuleEmpty;
    public final ItemFluidContainerForestry refractoryEmpty;

    private final Map<EnumContainerType, ItemFluidContainerForestry> containers =
            new EnumMap<>(EnumContainerType.class);

    public ItemRegistryFluids() {
        canEmpty = ItemRegistration.CAN.get();
        waxCapsuleEmpty = ItemRegistration.CAPSULE.get();
        refractoryEmpty = ItemRegistration.REFRACTORY.get();

        containers.put(EnumContainerType.CAN, canEmpty);
        containers.put(EnumContainerType.CAPSULE, waxCapsuleEmpty);
        containers.put(EnumContainerType.REFRACTORY, refractoryEmpty);
    }

    public ItemStack getContainer(EnumContainerType type, Fluids fluid) {
        if (fluid == null) {
            return ItemStack.EMPTY;
        }

        Fluid registeredFluid = fluid.getFluid();
        return registeredFluid == null
                ? ItemStack.EMPTY
                : getContainer(type, registeredFluid);
    }

    public ItemStack getContainer(EnumContainerType type, Fluid fluid) {
        if (fluid == null) {
            return ItemStack.EMPTY;
        }

        ItemFluidContainerForestry containerItem = containers.get(type);
        if (containerItem == null) {
            return ItemStack.EMPTY;
        }

        ItemStack container = new ItemStack(containerItem);

        IFluidHandlerItem fluidHandler =
                FluidUtil.getFluidHandler(container).orElse(null);

        if (fluidHandler == null) {
            return ItemStack.EMPTY;
        }

        int filledAmount = fluidHandler.fill(
                new FluidStack(fluid, Integer.MAX_VALUE),
                FluidAction.EXECUTE
        );

        return filledAmount > 0
                ? fluidHandler.getContainer()
                : ItemStack.EMPTY;
    }
}