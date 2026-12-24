package buildcraft.lib.fluid;

import dragonshoard.api.fuels.IFuel;
import dragonshoard.api.fuels.IFuelManager;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import net.minecraftforge.fluids.FluidStack;

public enum FuelRegistry
  implements IFuelManager
{
  INSTANCE;
  FuelRegistry() {
    this.fuels = new LinkedList<>();
  }
  private final List<IFuel> fuels;
  public <F extends IFuel> F addFuel(F fuel) {
    this.fuels.add((IFuel)fuel);
    return fuel;
  }

  public IFuel addFuel(FluidStack fluid, long powerPerCycle, int totalBurningTime) {
    return addFuel(new Fuel(fluid, powerPerCycle, totalBurningTime));
  }

  public IFuelManager.IDirtyFuel addDirtyFuel(FluidStack fuel, long powerPerCycle, int totalBurningTime, FluidStack residue) {
    return addFuel(new DirtyFuel(fuel, powerPerCycle, totalBurningTime, residue));
  }

  public Collection<IFuel> getFuels() {
    return this.fuels;
  }

  public IFuel getFuel(FluidStack fluid) {
    if (fluid == null) {
      return null;
    }
    for (IFuel fuel : this.fuels) {
      if (fuel.getFluid().isFluidEqual(fluid)) {
        return fuel;
      }
    }
    return null;
  }

  public static class Fuel implements IFuel {
    private final FluidStack fluid;
    private final long powerPerCycle;
    private final int totalBurningTime;

    public Fuel(FluidStack fluid, long powerPerCycle, int totalBurningTime) {
      this.fluid = fluid;
      this.powerPerCycle = powerPerCycle;
      this.totalBurningTime = totalBurningTime;
    }

    public FluidStack getFluid() {
      return this.fluid;
    }

    public long getPowerPerCycle() {
      return this.powerPerCycle;
    }

    public int getTotalBurningTime() {
      return this.totalBurningTime;
    }
  }

  public static class DirtyFuel
    extends Fuel implements IFuelManager.IDirtyFuel {
    private final FluidStack residue;

    public DirtyFuel(FluidStack fluid, long powerPerCycle, int totalBurningTime, FluidStack residue) {
      super(fluid, powerPerCycle, totalBurningTime);
      this.residue = residue;
    }

    public FluidStack getResidue() {
      return this.residue;
    }
  }
}
