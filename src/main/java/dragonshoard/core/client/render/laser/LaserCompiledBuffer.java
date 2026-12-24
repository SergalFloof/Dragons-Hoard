package dragonshoard.core.client.render.laser;

import java.util.Arrays;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LaserCompiledBuffer {

    private static final int DOUBLE_STRIDE = 5;
    private static final int INT_STRIDE = 2;

    private final int vertices;
    private final double[] doubleData;
    private final int[] intData;

    public LaserCompiledBuffer(int vertices, double[] doubleData, int[] intData) {
        this.vertices = vertices;
        this.doubleData = doubleData;
        this.intData = intData;
    }

    public void render(VertexConsumer consumer) {
        for (int i = 0; i < vertices; i++) {
            int doubleIndex = DOUBLE_STRIDE * i;
            int intIndex = INT_STRIDE * i;

            int color = intData[intIndex];
            int lightmap = intData[intIndex + 1];

            consumer.vertex(
                    doubleData[doubleIndex],
                    doubleData[doubleIndex + 1],
                    doubleData[doubleIndex + 2]
            );

            consumer.color(
                    color & 0xFF,
                    color >> 8 & 0xFF,
                    color >> 16 & 0xFF,
                    color >> 24 & 0xFF
            );

            consumer.uv(
                    (float) doubleData[doubleIndex + 3],
                    (float) doubleData[doubleIndex + 4]
            );

            consumer.uv2(
                    lightmap >> 16 & 0xFFFF,
                    lightmap & 0xFFFF
            );

            consumer.endVertex();
        }
    }

    public static class Builder implements ILaserRenderer {

        private final boolean useNormalColour;

        private double[] doubleData = new double[40];
        private int[] intData = new int[16];

        private int vertices;

        public Builder(boolean useNormalColour) {
            this.useNormalColour = useNormalColour;
        }

        @Override
        public void vertex(
                double x,
                double y,
                double z,
                double u,
                double v,
                int lightmap,
                float nx,
                float ny,
                float nz,
                float diffuse
        ) {
            ensureCapacity();

            int doubleIndex = DOUBLE_STRIDE * vertices;
            int intIndex = INT_STRIDE * vertices;

            doubleData[doubleIndex] = x;
            doubleData[doubleIndex + 1] = y;
            doubleData[doubleIndex + 2] = z;
            doubleData[doubleIndex + 3] = u;
            doubleData[doubleIndex + 4] = v;

            if (useNormalColour) {
                int color = (int) (diffuse * 255.0F);
                intData[intIndex] = color | color << 8 | color << 16 | 0xFF000000;
            } else {
                intData[intIndex] = -1;
            }

            intData[intIndex + 1] = lightmap;

            vertices++;
        }

        private void ensureCapacity() {
            int requiredDoubles = DOUBLE_STRIDE * (vertices + 1);
            int requiredInts = INT_STRIDE * (vertices + 1);

            if (requiredDoubles > doubleData.length) {
                doubleData = Arrays.copyOf(doubleData, doubleData.length * 2);
            }

            if (requiredInts > intData.length) {
                intData = Arrays.copyOf(intData, intData.length * 2);
            }
        }

        public LaserCompiledBuffer build() {
            return new LaserCompiledBuffer(
                    vertices,
                    Arrays.copyOf(doubleData, DOUBLE_STRIDE * vertices),
                    Arrays.copyOf(intData, INT_STRIDE * vertices)
            );
        }
    }
}