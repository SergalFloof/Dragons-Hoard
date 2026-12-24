package dragonshoard.core.client.render.laser;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class LaserCompiledList {

    private final LaserCompiledBuffer compiledBuffer;

    private LaserCompiledList(LaserCompiledBuffer compiledBuffer) {
        this.compiledBuffer = compiledBuffer;
    }

    public void render(VertexConsumer consumer) {
        compiledBuffer.render(consumer);
    }

    public static class Builder implements ILaserRenderer {

        private final LaserCompiledBuffer.Builder builder;

        public Builder(boolean useNormalColour) {
            this.builder = new LaserCompiledBuffer.Builder(useNormalColour);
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
            builder.vertex(
                    x, y, z,
                    u, v,
                    lightmap,
                    nx, ny, nz,
                    diffuse
            );
        }

        public LaserCompiledList build() {
            return new LaserCompiledList(builder.build());
        }
    }
}