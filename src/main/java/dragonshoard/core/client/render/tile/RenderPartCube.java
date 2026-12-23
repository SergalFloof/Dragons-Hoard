package buildcraft.lib.client.render.tile;

import buildcraft.lib.client.model.MutableVertex;
import javax.vecmath.Point3f;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderPartCube
{
  public final MutableVertex center = new MutableVertex();
  public double sizeX = 0.0625D, sizeY = 0.0625D, sizeZ = 0.0625D;

  public RenderPartCube() {
    this(0.0625D, 0.0625D, 0.0625D);
  }

  public RenderPartCube(double x, double y, double z) {
    this.center.positiond(x, y, z);
  }

  public void setWhiteTex() {
    ModelLoader.White white = ModelLoader.White.INSTANCE;

    this.center.texf(white.func_94214_a(8.0D), white.func_94207_b(8.0D));
  }

  public void render(BufferBuilder bb) {
    Point3f pos = this.center.positionvf();
    double x = pos.x;
    double y = pos.y;
    double z = pos.z;

    double rX = this.sizeX / 2.0D;
    double rY = this.sizeY / 2.0D;
    double rZ = this.sizeZ / 2.0D;

    vertex(bb, this.center, x - rX, y + rY, z + rZ);
    vertex(bb, this.center, x + rX, y + rY, z + rZ);
    vertex(bb, this.center, x + rX, y + rY, z - rZ);
    vertex(bb, this.center, x - rX, y + rY, z - rZ);

    vertex(bb, this.center, x - rX, y - rY, z - rZ);
    vertex(bb, this.center, x + rX, y - rY, z - rZ);
    vertex(bb, this.center, x + rX, y - rY, z + rZ);
    vertex(bb, this.center, x - rX, y - rY, z + rZ);

    vertex(bb, this.center, x - rX, y - rY, z + rZ);
    vertex(bb, this.center, x - rX, y + rY, z + rZ);
    vertex(bb, this.center, x - rX, y + rY, z - rZ);
    vertex(bb, this.center, x - rX, y - rY, z - rZ);

    vertex(bb, this.center, x + rX, y - rY, z - rZ);
    vertex(bb, this.center, x + rX, y + rY, z - rZ);
    vertex(bb, this.center, x + rX, y + rY, z + rZ);
    vertex(bb, this.center, x + rX, y - rY, z + rZ);

    vertex(bb, this.center, x - rX, y - rY, z - rZ);
    vertex(bb, this.center, x - rX, y + rY, z - rZ);
    vertex(bb, this.center, x + rX, y + rY, z - rZ);
    vertex(bb, this.center, x + rX, y - rY, z - rZ);

    vertex(bb, this.center, x + rX, y - rY, z + rZ);
    vertex(bb, this.center, x + rX, y + rY, z + rZ);
    vertex(bb, this.center, x - rX, y + rY, z + rZ);
    vertex(bb, this.center, x - rX, y - rY, z + rZ);
  }

  private static void vertex(BufferBuilder vb, MutableVertex center, double x, double y, double z) {
    vb.func_181662_b(x, y, z);
    center.renderColour(vb);
    center.renderTex(vb);
    center.renderLightMap(vb);
    vb.func_181675_d();
  }
}
