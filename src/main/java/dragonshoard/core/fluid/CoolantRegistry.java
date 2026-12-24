package buildcraft.lib.fluid;

import dragonshoard.api.fuels.ICoolant;
import dragonshoard.api.fuels.ICoolantManager;
import dragonshoard.api.fuels.ISolidCoolant;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public enum CoolantRegistry
  implements ICoolantManager
{
  INSTANCE; private final List<ISolidCoolant> solidCoolants;
  CoolantRegistry() {
    this.coolants = new LinkedList<>();
    this.solidCoolants = new LinkedList<>();
  }
  private final List<ICoolant> coolants;
  public ICoolant addCoolant(ICoolant coolant) {
    this.coolants.add(coolant);
    return coolant;
  }

  public ISolidCoolant addSolidCoolant(ISolidCoolant solidCoolant) {
    this.solidCoolants.add(solidCoolant);
    return solidCoolant;
  }

  public ICoolant addCoolant(FluidStack fluid, float degreesCoolingPerMB) {
    return addCoolant(new Coolant(fluid, degreesCoolingPerMB));
  }

  public ISolidCoolant addSolidCoolant(ItemStack solid, FluidStack fluid, float multiplier) {
    return addSolidCoolant(new SolidCoolant(solid, fluid, multiplier));
  }

  public Collection<ICoolant> getCoolants() {
    return this.coolants;
  }

  public Collection<ISolidCoolant> getSolidCoolants() {
    return this.solidCoolants;
  }

  public ICoolant getCoolant(FluidStack fluid) {
    if (fluid == null || fluid.amount == 0) {
      return null;
    }
    for (ICoolant coolant : this.coolants) {
      if (coolant.matchesFluid(fluid)) {
        return coolant;
      }
    }
    return null;
  }

  public float getDegreesPerMb(FluidStack fluid, float heat) {
    if (fluid == null || fluid.amount == 0) {
      return 0.0F;
    }
    for (ICoolant coolant : this.coolants) {
      float degrees = coolant.getDegreesCoolingPerMB(fluid, heat);
      if (degrees > 0.0F) {
        return degrees;
      }
    }
    return 0.0F;
  }

  public ISolidCoolant getSolidCoolant(ItemStack solid) {
    for (ISolidCoolant coolant : this.solidCoolants) {
      if (coolant.getFluidFromSolidCoolant(solid) != null) {
        return coolant;
      }
    }
    return null;
  }

  public static class Coolant implements ICoolant {
    private final FluidStack fluid;
    private final float degreesCoolingPerMB;

    public Coolant(FluidStack fluid, float degreesCoolingPerMB) {
      this.fluid = fluid;
      this.degreesCoolingPerMB = degreesCoolingPerMB;
    }

    public boolean matchesFluid(FluidStack stack) {
      return this.fluid.isFluidEqual(stack);
    }

    public float getDegreesCoolingPerMB(FluidStack stack, float heat) {
      if (matchesFluid(stack)) {
        return this.degreesCoolingPerMB;
      }
      return 0.0F;
    }
  }

  private static class SolidCoolant implements ISolidCoolant {
    private final ItemStack solid;
    private final FluidStack fluid;
    private final float multiplier;

    public SolidCoolant(ItemStack solid, FluidStack fluid, float multiplier) {
      this.solid = solid;
      this.fluid = fluid;
      this.multiplier = multiplier;
    }

    public FluidStack getFluidFromSolidCoolant(ItemStack stack) {
      if (stack == null || !stack.func_77969_a(this.solid)) {
        return null;
      }
      int liquidAmount = (int)((stack.func_190916_E() * this.fluid.amount) * this.multiplier / this.solid.func_190916_E());
      return new FluidStack(this.fluid.getFluid(), liquidAmount);
    }
  }
}
