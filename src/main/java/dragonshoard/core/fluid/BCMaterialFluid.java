package buildcraft.lib.fluid;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.MaterialLiquid;

public class BCMaterialFluid
  extends MaterialLiquid
{
  public BCMaterialFluid(MapColor color, boolean canBurn) {
    super(color);
    if (canBurn) {
      func_76226_g();
    }
  }

  public boolean func_76230_c() {
    return true;
  }
}
