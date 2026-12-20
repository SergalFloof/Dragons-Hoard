
package dragonshoard.arboretum.genetics.machine;

import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.core.machines.inventory.TankValidator;
import net.minecraftforge.fluids.FluidStack;

public class EthanolTankValidator extends TankValidator {

    @Override
    public String getTooltip() {
        return Fluids.BIO_ETHANOL.getFluid()
                .getFluidType()
                .getDescription()
                .getString();
    }

    @Override
    public boolean isValid(final FluidStack stack) {
        return !stack.isEmpty()
                && stack.getFluid() == Fluids.BIO_ETHANOL.getFluid();
    }
}
