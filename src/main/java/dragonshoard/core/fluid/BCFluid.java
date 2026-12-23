package buildcraft.lib.fluid;

import buildcraft.lib.misc.LocaleUtil;
import net.minecraft.block.material.MapColor;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

public class BCFluid
  extends Fluid
{
  private int colour = -1; private int light = -1; private int dark = -1;
  private boolean isFlammable = false;
  private int lightOpacity = 0;
  private MapColor mapColour = MapColor.field_151646_E;
  private int heat;
  private boolean heatable;
  private String blockName;

  public BCFluid(String fluidName, ResourceLocation still, ResourceLocation flowing) {
    super(fluidName, still, flowing);
    this.blockName = fluidName;
  }

  public String getBareLocalizedName(FluidStack stack) {
    return super.getLocalizedName(stack);
  }

  public String getLocalizedName(FluidStack stack) {
    if (this.heat <= 0 && !isHeatable()) return getBareLocalizedName(stack);
    String name = getBareLocalizedName(stack);
    return LocaleUtil.localize("buildcraft.fluid.heat_" + this.heat, new Object[] { name });
  }

  public void setMapColour(MapColor mapColour) {
    this.mapColour = mapColour;
  }

  public final MapColor getMapColour() {
    return this.mapColour;
  }

  public void setFlammable(boolean isFlammable) {
    this.isFlammable = isFlammable;
  }

  public final boolean isFlammable() {
    return this.isFlammable;
  }

  public void setLightOpacity(int lightOpacity) {
    this.lightOpacity = lightOpacity;
  }

  public final int getLightOpacity() {
    return this.lightOpacity;
  }

  public void setBlockName(String blockName) {
    this.blockName = blockName;
  }

  public String getBlockName() {
    return this.blockName;
  }

  public int getColor() {
    return this.colour;
  }

  public int getLightColour() {
    return this.light;
  }

  public int getDarkColour() {
    return this.dark;
  }

  public BCFluid setColour(int colour) {
    this.colour = colour;
    return this;
  }

  public BCFluid setColour(int light, int dark) {
    this.light = light;
    this.dark = dark;
    this.colour = -1;
    return this;
  }

  public BCFluid setHeat(int heat) {
    this.heat = heat;
    return this;
  }

  public int getHeatValue() {
    return this.heat;
  }

  public BCFluid setHeatable(boolean value) {
    this.heatable = value;
    return this;
  }

  public boolean isHeatable() {
    return this.heatable;
  }
}
