package dragonshoard.client.render.effects;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CrystalGrowthLightningFX extends TextureSheetParticle {

    private static final RandomSource RANDOM_GENERATOR =
            RandomSource.create();

    private static final int STEPS = 5;
    private static final int BRIGHTNESS = 13 << 4;

    /*
     * Overall size of the lightning effect.
     *
     * 1.0 = normal size
     * 0.5 = half size
     * 0.25 = quarter size
     */
    private static final double LENGTH_SCALE = 0.5;

    /*
     * Radius of the lightning around the crystal.
     *
     * This controls how far the lightning sits from
     * the crystal itself.
     */
    private static final double WRAP_RADIUS = 0.16;

    /*
     * Random movement applied to each point in the arc.
     *
     * Higher values make the lightning more chaotic.
     */
    private static final double ARC_JITTER = 0.06;

    /*
     * Thickness of the outer glow.
     */
    private static final double OUTER_SCALE = 0.02;

    /*
     * Thickness of the inner bolt.
     */
    private static final double INNER_SCALE = 0.01;
    
    private static final double ROTATION_SPEED = 0.08;

    private final double[][] precomputedSteps;

    private final double[] vertices =
            new double[3];

    private final double[] verticesWithUV =
            new double[3];

    private boolean hasData = false;

    private CrystalGrowthLightningFX(
            ClientLevel level,
            double x,
            double y,
            double z,
            double r,
            double g,
            double b
    ) {
        this(
                level,
                x,
                y,
                z,
                r,
                g,
                b,
                6
        );

        this.regen();
    }

    protected CrystalGrowthLightningFX(
            ClientLevel level,
            double x,
            double y,
            double z,
            double r,
            double g,
            double b,
            int maxAge
    ) {
        super(
                level,
                x,
                y,
                z,
                r,
                g,
                b
        );

        this.precomputedSteps =
                new double[STEPS][3];

        this.xd = 0;
        this.yd = 0;
        this.zd = 0;

        this.lifetime = maxAge;
    }

    /*
     * Generate an irregular arc around the crystal.
     *
     * The five points form most of a small loop around
     * the center of the particle.
     */
    protected void regen() {

        /*
         * Randomly choose which direction the arc rotates.
         */
        double direction =
                RANDOM_GENERATOR.nextBoolean()
                        ? 1.0
                        : -1.0;

        /*
         * Random starting angle.
         */
        double startAngle =
                RANDOM_GENERATOR.nextDouble()
                        * Math.PI * 2.0;

        /*
         * The arc covers most of a circle rather than
         * making a complete closed ring.
         */
        double angleStep =
                direction
                        * (
                                Math.PI * 1.6
                                / (STEPS - 1)
                        );

        for (int s = 0; s < STEPS; s++) {

            double angle =
                    startAngle
                            + angleStep * s;

            /*
             * Slightly change the radius for every
             * segment so the effect isn't a perfect ring.
             */
            double radius =
                    WRAP_RADIUS
                            + (
                                    RANDOM_GENERATOR
                                            .nextDouble()
                                    - 0.5
                            ) * ARC_JITTER;

            /*
             * Randomly disturb the position in all
             * three dimensions.
             */
            double jitterX =
                    (
                            RANDOM_GENERATOR
                                    .nextDouble()
                            - 0.5
                    ) * ARC_JITTER;

            double jitterY =
                    (
                            RANDOM_GENERATOR
                                    .nextDouble()
                            - 0.5
                    ) * ARC_JITTER;

            double jitterZ =
                    (
                            RANDOM_GENERATOR
                                    .nextDouble()
                            - 0.5
                    ) * ARC_JITTER;

            /*
             * Create the circular path around the
             * crystal.
             *
             * The X/Z plane makes the lightning wrap
             * horizontally around the crystal.
             */
            this.precomputedSteps[s][0] =
                    Math.cos(angle)
                            * radius
                            + jitterX;

            this.precomputedSteps[s][1] =
                    jitterY;

            this.precomputedSteps[s][2] =
                    Math.sin(angle)
                            * radius
                            + jitterZ;
        }
    }

    protected int getSteps() {
        return STEPS;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        this.yd -=
                0.04D * this.gravity;

        this.move(
                this.xd,
                this.yd,
                this.zd
        );

        this.xd *= 0.9800000190734863D;
        this.yd *= 0.9800000190734863D;
        this.zd *= 0.9800000190734863D;
    }

    @Override
    public void render(
            VertexConsumer buffer,
            Camera renderInfo,
            float partialTicks
    ) {
        System.out.println(
                ">>> CrystalGrowthLightningFX.render() CALLED <<<"
        );

        var cameraPosition = renderInfo.getPosition();

        float x = (float)(this.x - cameraPosition.x());
        float y = (float)(this.y - cameraPosition.y());
        float z = (float)(this.z - cameraPosition.z());

        float size = 0.2F;

        buffer.vertex(
                x - size, y - size, z
        ).uv(
                0.5F, 0.5F
        ).color(
                1.0F, 0.0F, 1.0F, 1.0F
        ).uv2(
                240, 240
        ).endVertex();

        buffer.vertex(
                x - size, y + size, z
        ).uv(
                0.5F, 0.5F
        ).color(
                1.0F, 0.0F, 1.0F, 1.0F
        ).uv2(
                240, 240
        ).endVertex();

        buffer.vertex(
                x + size, y + size, z
        ).uv(
                0.5F, 0.5F
        ).color(
                1.0F, 0.0F, 1.0F, 1.0F
        ).uv2(
                240, 240
        ).endVertex();

        buffer.vertex(
                x + size, y - size, z
        ).uv(
                0.5F, 0.5F
        ).color(
                1.0F, 0.0F, 1.0F, 1.0F
        ).uv2(
                240, 240
        ).endVertex();
    }

    private void clear() {
        this.hasData = false;
    }

    private void draw(
            float red,
            float green,
            float blue,
            VertexConsumer buffer,
            double[] a,
            double[] b,
            float u,
            float v
    ) {
        if (this.hasData) {

            buffer.vertex(
                            a[0],
                            a[1],
                            a[2]
                    )
                    .uv(u, v)
                    .color(
                            red,
                            green,
                            blue,
                            this.alpha
                    )
                    .uv2(
                            BRIGHTNESS,
                            BRIGHTNESS
                    )
                    .endVertex();

            buffer.vertex(
                            this.vertices[0],
                            this.vertices[1],
                            this.vertices[2]
                    )
                    .uv(u, v)
                    .color(
                            red,
                            green,
                            blue,
                            this.alpha
                    )
                    .uv2(
                            BRIGHTNESS,
                            BRIGHTNESS
                    )
                    .endVertex();

            buffer.vertex(
                            this.verticesWithUV[0],
                            this.verticesWithUV[1],
                            this.verticesWithUV[2]
                    )
                    .uv(u, v)
                    .color(
                            red,
                            green,
                            blue,
                            this.alpha
                    )
                    .uv2(
                            BRIGHTNESS,
                            BRIGHTNESS
                    )
                    .endVertex();

            buffer.vertex(
                            b[0],
                            b[1],
                            b[2]
                    )
                    .uv(u, v)
                    .color(
                            red,
                            green,
                            blue,
                            this.alpha
                    )
                    .uv2(
                            BRIGHTNESS,
                            BRIGHTNESS
                    )
                    .endVertex();
        }

        this.hasData = true;

        for (int i = 0; i < 3; i++) {

            this.vertices[i] =
                    a[i];

            this.verticesWithUV[i] =
                    b[i];
        }
    }

    protected double[][] getPrecomputedSteps() {
        return this.precomputedSteps;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Factory
            implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet spriteSet;

        public Factory(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public Particle createParticle(
                SimpleParticleType type,
                ClientLevel level,
                double x,
                double y,
                double z,
                double xSpeed,
                double ySpeed,
                double zSpeed
        ) {
        	System.out.println(
                    ">>> CrystalGrowthLightningFX.Factory.createParticle() CALLED <<<"
            );
            CrystalGrowthLightningFX lightning =
                    new CrystalGrowthLightningFX(
                            level,
                            x,
                            y,
                            z,
                            xSpeed,
                            ySpeed,
                            zSpeed
                    );

            lightning.pickSprite(
                    this.spriteSet
            );

            return lightning;
        }
    }
}