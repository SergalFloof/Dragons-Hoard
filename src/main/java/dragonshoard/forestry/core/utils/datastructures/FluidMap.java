
package dragonshoard.forestry.core.utils.datastructures;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

public class FluidMap<T> extends StackMap<Fluid, T> {

    private static final long serialVersionUID = 15891293315299994L;

    @Override
    protected boolean areEqual(Fluid a, Object b) {
        if (b instanceof FluidStack) {
            return ((FluidStack) b).getFluid() == a;
        }

        if (b instanceof Fluid) {
            return b == a;
        }

        if (b instanceof String) {
            Fluid fluid = getFluid((String) b);
            return fluid == a;
        }

        return false;
    }

    @Override
    protected boolean isValidKey(Object key) {
        return key instanceof FluidStack
                || key instanceof Fluid
                || key instanceof String;
    }

    @Override
    protected Fluid getStack(Object key) {
        if (key instanceof FluidStack) {
            return ((FluidStack) key).getFluid();
        }

        if (key instanceof Fluid) {
            return (Fluid) key;
        }

        if (key instanceof String) {
            return getFluid((String) key);
        }

        return null;
    }

    private static Fluid getFluid(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        return id == null ? null : ForgeRegistries.FLUIDS.getValue(id);
    }
}
