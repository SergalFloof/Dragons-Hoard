package buildcraft.lib.debug;

import buildcraft.lib.client.model.ModelUtil;
import buildcraft.lib.client.model.MutableQuad;
import buildcraft.lib.client.render.DetachedRenderer;
import javax.vecmath.Point3f;
import javax.vecmath.Tuple3f;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public enum DebugRenderHelper
  implements DetachedRenderer.IDetachedRenderer
{
  INSTANCE;

  private static final MutableQuad[] smallCuboid;

  static {
    smallCuboid = new MutableQuad[6];
    Point3f point3f1 = new Point3f(0.5F, 0.5F, 0.5F);
    Point3f point3f2 = new Point3f(0.25F, 0.25F, 0.25F);

    for (EnumFacing face : EnumFacing.field_82609_l) {
      MutableQuad quad = ModelUtil.createFace(face, (Tuple3f)point3f1, (Tuple3f)point3f2, null);
      quad.lightf(1.0F, 1.0F);
      smallCuboid[face.ordinal()] = quad;
    }
  }

  @SideOnly(Side.CLIENT)
  public void render(EntityPlayer player, float partialTicks) {
    IAdvDebugTarget target = BCAdvDebugging.INSTANCE.targetClient;
    if (target == null)
      return;
    if (!target.doesExistInWorld());

    DetachedRenderer.IDetachedRenderer renderer = target.getDebugRenderer();
    if (renderer != null) {
      renderer.render(player, partialTicks);
    }
  }

  public static void renderAABB(BufferBuilder bb, AxisAlignedBB aabb, int colour) {
    bb.func_178969_c(0.0D, 0.0D, 0.0D);
    for (EnumFacing face : EnumFacing.field_82609_l) {
      MutableQuad quad = ModelUtil.createFace(face, (Tuple3f)new Point3f(

            (float)(aabb.func_189972_c()).field_72450_a,
            (float)(aabb.func_189972_c()).field_72448_b,
            (float)(aabb.func_189972_c()).field_72449_c), (Tuple3f)new Point3f((float)(aabb.field_72336_d - aabb.field_72340_a) / 2.0F, (float)(aabb.field_72337_e - aabb.field_72338_b) / 2.0F, (float)(aabb.field_72334_f - aabb.field_72339_c) / 2.0F), null);

      quad.lightf(1.0F, 1.0F);
      quad.texFromSprite((TextureAtlasSprite)ModelLoader.White.INSTANCE);
      quad.colouri(colour);
      quad.render(bb);
    }
  }

  public static void renderSmallCuboid(BufferBuilder bb, BlockPos pos, int colour) {
    bb.func_178969_c(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
    for (MutableQuad q : smallCuboid) {
      q.texFromSprite((TextureAtlasSprite)ModelLoader.White.INSTANCE);
      q.colouri(colour);
      q.render(bb);
    }
    bb.func_178969_c(0.0D, 0.0D, 0.0D);
  }
}
