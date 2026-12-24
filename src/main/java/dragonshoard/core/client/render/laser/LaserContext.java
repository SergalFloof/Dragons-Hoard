package dragonshoard.core.client.render.laser;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LaserContext {

    public final Matrix4f matrix;

    private final Vector3f point = new Vector3f();
    private final Vector4f normal = new Vector4f();

    private final ILaserRenderer renderer;

    public final double length;

    private final boolean useNormalColour;
    private final boolean drawBothSides;
    private final int minBlockLight;

    private int index;

    private final double[] x = new double[4];
    private final double[] y = new double[4];
    private final double[] z = new double[4];
    private final double[] u = new double[4];
    private final double[] v = new double[4];

    private final int[] light = new int[4];

    private final float[] faceNormal = {0.0F, 1.0F, 0.0F};

    private float diffuse;

    public LaserContext(
            ILaserRenderer renderer,
            LaserData_BC8 data,
            boolean useNormalColour,
            boolean isCullEnabled
    ) {
        this.renderer = renderer;
        this.useNormalColour = useNormalColour;
        this.drawBothSides = isCullEnabled;
        this.minBlockLight = data.minBlockLight;

        Vec3 delta = data.start.subtract(data.end);

        double dx = delta.x;
        double dy = delta.y;
        double dz = delta.z;

        double realLength = delta.length();

        this.length = realLength / data.scale;

        double angleZ = Math.PI - Math.atan2(dz, dx);
        double angleY;

        if (dx == 0.0D && dz == 0.0D) {
            angleY = dy < 0.0D
                    ? Math.PI / 2.0D
                    : -Math.PI / 2.0D;
        } else {
            dx = Math.sqrt(realLength * realLength - dy * dy);
            angleY = -Math.atan2(dy, dx);
        }

        this.matrix = new Matrix4f()
                .identity()
                .translate(
                        (float) data.start.x,
                        (float) data.start.y,
                        (float) data.start.z
                )
                .scale((float) data.scale)
                .rotateY((float) angleZ)
                .rotateZ((float) angleY);
    }

    public void addPoint(
            double xIn,
            double yIn,
            double zIn,
            double uIn,
            double vIn
    ) {
        point.set((float) xIn, (float) yIn, (float) zIn);
        matrix.transformPosition(point);

        int lightmap = LaserRenderer_BC8.computeLightmap(
                point.x,
                point.y,
                point.z,
                minBlockLight
        );

        x[index] = point.x;
        y[index] = point.y;
        z[index] = point.z;
        u[index] = uIn;
        v[index] = vIn;
        light[index] = lightmap;

        index++;

        if (index == 4) {
            index = 0;

            vertex(0);
            vertex(1);
            vertex(2);
            vertex(3);

            if (drawBothSides) {
                faceNormal[0] = -faceNormal[0];
                faceNormal[1] = -faceNormal[1];
                faceNormal[2] = -faceNormal[2];

                diffuse = diffuseLight(
                        faceNormal[0],
                        faceNormal[1],
                        faceNormal[2]
                );

                vertex(3);
                vertex(2);
                vertex(1);
                vertex(0);
            }

            faceNormal[0] = 0.0F;
            faceNormal[1] = 1.0F;
            faceNormal[2] = 0.0F;
        }
    }

    public void setFaceNormal(double nx, double ny, double nz) {
        if (!useNormalColour) {
            return;
        }

        normal.set(
                (float) nx,
                (float) ny,
                (float) nz,
                0.0F
        );

        matrix.transform(normal);

        faceNormal[0] = normal.x;
        faceNormal[1] = normal.y;
        faceNormal[2] = normal.z;

        diffuse = diffuseLight(
                faceNormal[0],
                faceNormal[1],
                faceNormal[2]
        );
    }

    private void vertex(int i) {
        if (useNormalColour) {
            renderer.vertex(
                    x[i], y[i], z[i],
                    u[i], v[i],
                    light[i],
                    faceNormal[0],
                    faceNormal[1],
                    faceNormal[2],
                    diffuse
            );
        } else {
            renderer.vertex(
                    x[i], y[i], z[i],
                    u[i], v[i],
                    light[i],
                    0.0F, 1.0F, 0.0F,
                    1.0F
            );
        }
    }

    private static float diffuseLight(float x, float y, float z) {
        boolean up = y >= 0.0F;

        float xx = x * x;
        float yy = y * y;
        float zz = z * z;

        float total = xx + yy + zz;

        if (total == 0.0F) {
            return 0.0F;
        }

        float light = (xx * 0.6F + zz * 0.8F) / total;

        float yLight = yy / total;

        if (!up) {
            yLight *= 0.5F;
        }

        return light + yLight;
    }
}