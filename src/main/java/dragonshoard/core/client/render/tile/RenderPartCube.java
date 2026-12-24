package dragonshoard.core.client.render.tile;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.core.client.model.MutableVertex;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderPartCube {

    public final MutableVertex center = new MutableVertex();

    public double sizeX = 0.0625D;
    public double sizeY = 0.0625D;
    public double sizeZ = 0.0625D;

    public RenderPartCube() {
        this(0.0625D, 0.0625D, 0.0625D);
    }

    public RenderPartCube(double x, double y, double z) {
        this.center.positiond(x, y, z);
    }

    public void setWhiteTex() {
        center.texf(0.5F, 0.5F);
    }

    public void render(VertexConsumer consumer) {
        Vector3f pos = center.positionvf();

        double x = pos.x;
        double y = pos.y;
        double z = pos.z;

        double rX = sizeX / 2.0D;
        double rY = sizeY / 2.0D;
        double rZ = sizeZ / 2.0D;

        vertex(consumer, x - rX, y + rY, z + rZ);
        vertex(consumer, x + rX, y + rY, z + rZ);
        vertex(consumer, x + rX, y + rY, z - rZ);
        vertex(consumer, x - rX, y + rY, z - rZ);

        vertex(consumer, x - rX, y - rY, z - rZ);
        vertex(consumer, x + rX, y - rY, z - rZ);
        vertex(consumer, x + rX, y - rY, z + rZ);
        vertex(consumer, x - rX, y - rY, z + rZ);

        vertex(consumer, x - rX, y - rY, z + rZ);
        vertex(consumer, x - rX, y + rY, z + rZ);
        vertex(consumer, x - rX, y + rY, z - rZ);
        vertex(consumer, x - rX, y - rY, z - rZ);

        vertex(consumer, x + rX, y - rY, z - rZ);
        vertex(consumer, x + rX, y + rY, z - rZ);
        vertex(consumer, x + rX, y + rY, z + rZ);
        vertex(consumer, x + rX, y - rY, z + rZ);

        vertex(consumer, x - rX, y - rY, z - rZ);
        vertex(consumer, x - rX, y + rY, z - rZ);
        vertex(consumer, x + rX, y + rY, z - rZ);
        vertex(consumer, x + rX, y - rY, z - rZ);

        vertex(consumer, x + rX, y - rY, z + rZ);
        vertex(consumer, x + rX, y + rY, z + rZ);
        vertex(consumer, x - rX, y + rY, z + rZ);
        vertex(consumer, x - rX, y - rY, z + rZ);
    }

    private void vertex(
            VertexConsumer consumer,
            double x,
            double y,
            double z) {

        MutableVertex vertex = new MutableVertex(center);
        vertex.positiond(x, y, z);
        vertex.render(consumer);
    }
}