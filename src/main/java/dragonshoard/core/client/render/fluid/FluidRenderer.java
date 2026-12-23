package buildcraft.lib.client.render.fluid;

import buildcraft.lib.client.model.MutableVertex;
import buildcraft.lib.misc.MathUtil;
import buildcraft.lib.misc.RenderUtil;
import buildcraft.lib.misc.SpriteUtil;
import buildcraft.lib.misc.VecUtil;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.profiler.Profiler;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class FluidRenderer
{
  private static final EnumMap<FluidSpriteType, Map<String, TextureAtlasSprite>> fluidSprites = new EnumMap<>(FluidSpriteType.class);

  public static final MutableVertex vertex = new MutableVertex();
  private static final boolean[] DEFAULT_FACES = new boolean[] { true, true, true, true, true, true };
  private static BufferBuilder bb;
  private static TextureAtlasSprite sprite;
  private static TexMap texmap;
  private static boolean invertU;
  private static boolean invertV;
  private static double xTexDiff;
  private static double yTexDiff;
  private static double zTexDiff;

  static {
    vertex.lighti(15, 15);
    for (FluidSpriteType type : FluidSpriteType.values()) {
      fluidSprites.put(type, new HashMap<>());
    }
  }

  public static void onTextureStitchPre(TextureMap map) {
    for (FluidSpriteType type : FluidSpriteType.values()) {
      ((Map)fluidSprites.get(type)).clear();
    }
    Map<ResourceLocation, SpriteFluidFrozen> spritesStitched = new HashMap<>();
    for (Fluid fluid : FluidRegistry.getRegisteredFluids().values()) {
      ResourceLocation still = fluid.getStill();
      ResourceLocation flowing = fluid.getFlowing();
      if (still == null || flowing == null) {
        throw new IllegalStateException("Encountered a fluid with a null still sprite! (" + fluid.getName() + " - " +
            FluidRegistry.getDefaultFluidName(fluid) + ")");
      }
      if (spritesStitched.containsKey(still)) {
        ((Map)fluidSprites.get(FluidSpriteType.FROZEN)).put(fluid.getName(), spritesStitched.get(still));
      } else {
        SpriteFluidFrozen spriteFrozen = new SpriteFluidFrozen(still);
        spritesStitched.put(still, spriteFrozen);
        if (!map.setTextureEntry(spriteFrozen)) {
          throw new IllegalStateException("Failed to set the frozen variant of " + still + "!");
        }
        ((Map<String, SpriteFluidFrozen>)fluidSprites.get(FluidSpriteType.FROZEN)).put(fluid.getName(), spriteFrozen);
      }

      ((Map<String, TextureAtlasSprite>)fluidSprites.get(FluidSpriteType.STILL)).put(fluid.getName(), map.func_174942_a(still));
      ((Map<String, TextureAtlasSprite>)fluidSprites.get(FluidSpriteType.FLOWING)).put(fluid.getName(), map.func_174942_a(flowing));
    }
  }

  public static void renderFluid(FluidSpriteType type, IFluidTank tank, Vec3d min, Vec3d max, BufferBuilder bbIn, boolean[] sideRender) {
    renderFluid(type, tank.getFluid(), tank.getCapacity(), min, max, bbIn, sideRender);
  }

  public static void renderFluid(FluidSpriteType type, FluidStack fluid, int cap, Vec3d min, Vec3d max, BufferBuilder bbIn, boolean[] sideRender) {
    renderFluid(type, fluid, (fluid == null) ? 0.0D : fluid.amount, cap, min, max, bbIn, sideRender);
  }

  public static void renderFluid(FluidSpriteType type, FluidStack fluid, double amount, double cap, Vec3d min, Vec3d max, BufferBuilder bbIn, boolean[] sideRender) {
    Vec3d realMin, realMax;
    if (fluid == null || fluid.getFluid() == null || amount <= 0.0D) {
      return;
    }
    Profiler prof = (Minecraft.func_71410_x()).field_71424_I;
    prof.func_76320_a("fluid");
    if (sideRender == null) {
      sideRender = DEFAULT_FACES;
    }

    double height = MathHelper.func_151237_a(amount / cap, 0.0D, 1.0D);

    if (fluid.getFluid().isGaseous(fluid)) {
      realMin = VecUtil.replaceValue(min, EnumFacing.Axis.Y, MathUtil.interp(1.0D - height, min.field_72448_b, max.field_72448_b));
      realMax = max;
    } else {
      realMin = min;
      realMax = VecUtil.replaceValue(max, EnumFacing.Axis.Y, MathUtil.interp(height, min.field_72448_b, max.field_72448_b));
    }

    bb = bbIn;

    if (type == null) {
      type = FluidSpriteType.STILL;
    }
    sprite = getFluidSprite(type, fluid);

    double xs = realMin.field_72450_a;
    double ys = realMin.field_72448_b;
    double zs = realMin.field_72449_c;

    double xb = realMax.field_72450_a;
    double yb = realMax.field_72448_b;
    double zb = realMax.field_72449_c;

    if (type == FluidSpriteType.FROZEN) {
      if (min.field_72450_a > 1.0D) {
        xTexDiff = Math.floor(min.field_72450_a);
      } else if (min.field_72450_a < 0.0D) {
        xTexDiff = Math.floor(min.field_72450_a);
      } else {
        xTexDiff = 0.0D;
      }
      if (min.field_72448_b > 1.0D) {
        yTexDiff = Math.floor(min.field_72448_b);
      } else if (min.field_72448_b < 0.0D) {
        yTexDiff = Math.floor(min.field_72448_b);
      } else {
        yTexDiff = 0.0D;
      }
      if (min.field_72449_c > 1.0D) {
        zTexDiff = Math.floor(min.field_72449_c);
      } else if (min.field_72449_c < 0.0D) {
        zTexDiff = Math.floor(min.field_72449_c);
      } else {
        zTexDiff = 0.0D;
      }
    } else {
      xTexDiff = 0.0D;
      yTexDiff = 0.0D;
      zTexDiff = 0.0D;
    }

    vertex.colouri(RenderUtil.swapARGBforABGR(fluid.getFluid().getColor(fluid)));

    texmap = TexMap.XZ;

    invertU = false;
    invertV = false;
    if (sideRender[EnumFacing.UP.ordinal()]) {
      vertex(xs, yb, zb);
      vertex(xb, yb, zb);
      vertex(xb, yb, zs);
      vertex(xs, yb, zs);
    }

    if (sideRender[EnumFacing.DOWN.ordinal()]) {
      vertex(xs, ys, zs);
      vertex(xb, ys, zs);
      vertex(xb, ys, zb);
      vertex(xs, ys, zb);
    }

    texmap = TexMap.ZY;
    if (sideRender[EnumFacing.WEST.ordinal()]) {
      vertex(xs, ys, zs);
      vertex(xs, ys, zb);
      vertex(xs, yb, zb);
      vertex(xs, yb, zs);
    }

    if (sideRender[EnumFacing.EAST.ordinal()]) {
      vertex(xb, yb, zs);
      vertex(xb, yb, zb);
      vertex(xb, ys, zb);
      vertex(xb, ys, zs);
    }

    texmap = TexMap.XY;
    if (sideRender[EnumFacing.NORTH.ordinal()]) {
      vertex(xs, yb, zs);
      vertex(xb, yb, zs);
      vertex(xb, ys, zs);
      vertex(xs, ys, zs);
    }

    if (sideRender[EnumFacing.SOUTH.ordinal()]) {
      vertex(xs, ys, zb);
      vertex(xb, ys, zb);
      vertex(xb, yb, zb);
      vertex(xs, yb, zb);
    }

    sprite = null;
    texmap = null;
    bb = null;
    prof.func_76319_b();
  }

  public static TextureAtlasSprite getFluidSprite(FluidSpriteType type, FluidStack fluid) {
    return getFluidSprite(type, fluid.getFluid());
  }

  public static TextureAtlasSprite getFluidSprite(FluidSpriteType type, Fluid fluid) {
    if (fluid == null) {
      return SpriteUtil.missingSprite();
    }
    TextureAtlasSprite s = (TextureAtlasSprite)((Map)fluidSprites.get(type)).get(fluid.getName());
    return (s != null) ? s : SpriteUtil.missingSprite();
  }

  private static void vertex(double x, double y, double z) {
    vertex.positiond(x, y, z);
    texmap.apply(x - xTexDiff, y - yTexDiff, z - zTexDiff);
    vertex.renderAsBlock(bb);
  }

  public static void drawFluidForGui(FluidStack fluid, double startX, double startY, double endX, double endY) {
    sprite = (TextureAtlasSprite)((Map)fluidSprites.get(FluidSpriteType.STILL)).get(fluid.getFluid().getName());
    if (sprite == null) {
      sprite = Minecraft.func_71410_x().func_147117_R().func_174944_f();
    }
    (Minecraft.func_71410_x()).field_71446_o.func_110577_a(TextureMap.field_110575_b);
    RenderUtil.setGLColorFromInt(fluid.getFluid().getColor(fluid));

    Tessellator tess = Tessellator.func_178181_a();
    bb = tess.func_178180_c();
    bb.func_181668_a(7, DefaultVertexFormats.field_181707_g);

    double diffX = endX - startX;
    double diffY = endY - startY;

    int stepX = (diffX > 0.0D) ? 16 : -16;
    int stepY = (diffY > 0.0D) ? 16 : -16;

    int loopCountX = (int)Math.abs(diffX / 16.0D);
    int loopCountY = (int)Math.abs(diffY / 16.0D);

    double x = startX;
    for (int xc = 0; xc < loopCountX; xc++) {
      double y = startY;
      for (int yc = 0; yc < loopCountY; yc++) {
        guiVertex(x, y, 0.0D, 0.0D);
        guiVertex(x + stepX, y, 16.0D, 0.0D);
        guiVertex(x + stepX, y + stepY, 16.0D, 16.0D);
        guiVertex(x, y + stepY, 0.0D, 16.0D);
        y += stepY;
      }
      x += stepX;
    }

    if (diffX % 16.0D != 0.0D) {
      double additionalWidth = diffX % 16.0D;
      x = endX - additionalWidth;
      double xTex = Math.abs(additionalWidth);
      double y = startY;
      for (int yc = 0; yc < loopCountY; y++) {
        guiVertex(x, y, 0.0D, 0.0D);
        guiVertex(endX, y, xTex, 0.0D);
        guiVertex(endX, y + stepY, xTex, 16.0D);
        guiVertex(x, y + stepY, 0.0D, 16.0D);
        y += stepY;
      }
    }

    if (diffY % 16.0D != 0.0D) {
      double additionalHeight = diffY % 16.0D;
      double y = endY - additionalHeight;
      double yTex = Math.abs(additionalHeight);
      x = startX;
      for (int i = 0; i < loopCountX; i++) {
        guiVertex(x, y, 0.0D, 0.0D);
        guiVertex(x + stepX, y, 16.0D, 0.0D);
        guiVertex(x + stepX, endY, 16.0D, yTex);
        guiVertex(x, endY, 0.0D, yTex);
        x += stepX;
      }
    }

    if (diffX % 16.0D != 0.0D && diffY % 16.0D != 0.0D) {
      double w = diffX % 16.0D;
      double h = diffY % 16.0D;
      x = endX - w;
      double y = endY - h;
      double tx = (w < 0.0D) ? -w : w;
      double ty = (h < 0.0D) ? -h : h;
      guiVertex(x, y, 0.0D, 0.0D);
      guiVertex(endX, y, tx, 0.0D);
      guiVertex(endX, endY, tx, ty);
      guiVertex(x, endY, 0.0D, ty);
    }

    tess.func_78381_a();
    GlStateManager.func_179124_c(1.0F, 1.0F, 1.0F);
    sprite = null;
    bb = null;
  }

  private static void guiVertex(double x, double y, double u, double v) {
    float ru = sprite.func_94214_a(u);
    float rv = sprite.func_94207_b(v);
    bb.func_181662_b(x, y, 0.0D);
    bb.func_187315_a(ru, rv);
    bb.func_181675_d();
  }

  private enum TexMap
  {
    XY(true, true),
    XZ(true, false),
    ZY(false, true);

    private final boolean ux;

    private final boolean vy;

    TexMap(boolean ux, boolean vy) {
      this.ux = ux;
      this.vy = vy;
    }

    private void apply(double x, double y, double z) {
      double realu = this.ux ? x : z;
      double realv = this.vy ? y : z;
      if (FluidRenderer.invertU) {
        realu = 1.0D - realu;
      }
      if (FluidRenderer.invertV) {
        realv = 1.0D - realv;
      }
      FluidRenderer.vertex.texf(FluidRenderer.sprite.func_94214_a(realu * 16.0D), FluidRenderer.sprite.func_94207_b(realv * 16.0D));
    }
  }

  public static class TankSize {
    public final Vec3d min;
    public final Vec3d max;

    public TankSize(int sx, int sy, int sz, int ex, int ey, int ez) {
      this((new Vec3d(sx, sy, sz)).func_186678_a(0.0625D), (new Vec3d(ex, ey, ez)).func_186678_a(0.0625D));
    }

    public TankSize(Vec3d min, Vec3d max) {
      this.min = min;
      this.max = max;
    }

    public TankSize shrink(double by) {
      return shrink(by, by, by);
    }

    public TankSize shrink(double x, double y, double z) {
      return new TankSize(this.min.func_72441_c(x, y, z), this.max.func_178786_a(x, y, z));
    }

    public TankSize shink(Vec3d by) {
      return shrink(by.field_72450_a, by.field_72448_b, by.field_72449_c);
    }

    public TankSize rotateY() {
      Vec3d _min = rotateY(this.min);
      Vec3d _max = rotateY(this.max);
      return new TankSize(VecUtil.min(_min, _max), VecUtil.max(_min, _max));
    }

    private static Vec3d rotateY(Vec3d vec) {
      return new Vec3d(1.0D - vec.field_72449_c, vec.field_72448_b, vec.field_72450_a);
    }
  }
}
